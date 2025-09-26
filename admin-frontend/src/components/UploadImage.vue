<template>
  <div class="upload-image" ref="rootRef" @paste="onPaste">
    <el-upload
      ref="uploadRef"
      :action="uploadAction"
      :headers="headers"
      :show-file-list="false"
      :on-success="onSuccess"
      :on-error="onError"
      :before-upload="() => false"
      :on-change="handleFileChange"
      @change="handleFileChange"
      :auto-upload="false"
      accept="image/*"
      :drag="true">
      <div v-if="modelValue" class="preview">
        <img :src="displayUrl" alt="preview" />
        <div class="mask">
          <div class="actions">
            <el-button size="small" @click.stop="chooseFile">更换</el-button>
            <el-button size="small" @click.stop="editCurrent">裁剪替换</el-button>
            <el-button size="small" @click.stop="copyUrl">复制地址</el-button>
            <a :href="displayUrl" target="_blank"><el-button size="small" @click.stop>打开</el-button></a>
            <el-button size="small" type="danger" @click.stop="clearImage">清除</el-button>
          </div>
        </div>
        <div v-if="progress>0 && progress<100" class="progress">
          <div class="bar" :style="{ width: progress+'%' }"></div>
        </div>
      </div>
      <div v-else class="dropzone" :class="{ dragging: isDragging }" @dragover.prevent="isDragging=true" @dragleave="isDragging=false">
        <div class="icon">📤</div>
        <div class="title">拖拽或点击上传图片</div>
        <div class="hint">支持粘贴截图 · 最多 5MB · 将自动压缩</div>
        <div class="link"><a href="javascript:void(0)" @click.stop="showUrlInput=true">从链接导入</a></div>
      </div>
    </el-upload>

    <input ref="fileInput" type="file" accept="image/*" style="display:none" @change="onFilePicked">

    <el-dialog v-model="showUrlInput" title="从链接导入图片" width="520px" :append-to-body="true" :destroy-on-close="true">
      <el-input v-model="urlToImport" placeholder="粘贴图片直链，例如 https://.../image.jpg" />
      <template #footer>
        <el-button @click="showUrlInput=false">取消</el-button>
        <el-button type="primary" :loading="uploading" @click="importByUrl">导入</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="showCropper" title="裁剪图片" width="900px" :fullscreen="true" :append-to-body="true" :destroy-on-close="true" :close-on-click-modal="false" @opened="onDialogOpened" @closed="onCropperClosed">
      <div class="toolbar pro-toolbar">
        <div class="group">
          <span class="label">缩放</span>
          <el-button size="small" @click="zoom(-0.1)">-</el-button>
          <el-slider v-model="zoomRatio" :min="0.1" :max="5" :step="0.01" style="width:200px" @input="onZoomSlider" @change="onZoomSlider" />
          <el-button size="small" @click="zoom(0.1)">+</el-button>
          <span class="metric">{{ (zoomRatio*100).toFixed(0) }}%</span>
        </div>
        <div class="group">
          <span class="label">旋转</span>
          <el-button size="small" @click="rotate(-90)">-90°</el-button>
          <el-slider v-model="rotateDeg" :min="-180" :max="180" :step="1" style="width:200px" @input="onRotateSlider" @change="onRotateSlider" />
          <el-button size="small" @click="rotate(90)">+90°</el-button>
          <el-button size="small" @click="flipH">水平翻转</el-button>
          <el-button size="small" @click="flipV">垂直翻转</el-button>
        </div>
        <div class="group">
          <span class="label">比例</span>
          <el-button size="small" :type="aspect=='free'?'primary':'default'" @click="setAspect('free')">自由</el-button>
          <el-button size="small" :type="aspect=='1:1'?'primary':'default'" @click="setAspect('1:1')">1:1</el-button>
          <el-button size="small" :type="aspect=='4:3'?'primary':'default'" @click="setAspect('4:3')">4:3</el-button>
          <el-button size="small" :type="aspect=='16:9'?'primary':'default'" @click="setAspect('16:9')">16:9</el-button>
          <el-button size="small" :type="aspect=='3:2'?'primary':'default'" @click="setAspect('3:2')">3:2</el-button>
        </div>
        <div class="group">
          <el-button size="small" @click="dragMode('move')">移动图像</el-button>
          <el-button size="small" @click="dragMode('crop')">调整裁剪框</el-button>
          <el-button size="small" @click="fitToView">适应</el-button>
          <el-button size="small" @click="fillView">填充</el-button>
          <el-button size="small" @click="centerCrop">居中</el-button>
          <el-button size="small" @click="reset()">重置</el-button>
        </div>
        <div class="group">
          <span class="label">导出质量</span>
          <el-slider v-model="exportQuality" :min="0.6" :max="1" :step="0.01" style="width:160px" />
        </div>
        <div class="spacer" />
        <div class="group metrics">
          <span>裁剪区：{{ cropWidth }}×{{ cropHeight }} px</span>
        </div>
        <div class="group">
          <el-button size="small" @click="runSelfTest">自检</el-button>
          <el-button size="small" @click="forceCropBox">强制裁剪框</el-button>
        </div>
      </div>
      <div class="cropper-layout">
        <div class="cropper-wrap" ref="cropperWrapRef">
          <img v-if="tempImageUrl" ref="cropperImgRef" :src="tempImageUrl" alt="to-crop" crossorigin="anonymous" />
        </div>
        <div class="preview-pane">
          <div class="preview-title">预览</div>
          <div class="preview-box img-preview" ref="previewRef">
            <img v-if="previewUrl" :src="previewUrl" alt="preview" class="preview-fallback" />
          </div>
          <div class="preview-hint">拖动/缩放裁剪框查看效果</div>
        </div>
      </div>
      <template #footer>
        <el-button @click="cancelCrop">取消</el-button>
        <el-button type="primary" :loading="uploading" @click="confirmCrop">确定并上传</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { computed, ref, onBeforeUnmount, nextTick, watch } from 'vue';
import { ElMessage } from 'element-plus';
import { useAuthStore } from '../store/auth';
import http from '../api/http';
import Cropper from 'cropperjs';
import 'cropperjs/dist/cropper.css';
import { resolveAssetUrl, getApiBaseUrl } from '../utils/backend';

const props = defineProps<{ modelValue: string | undefined; enableCrop?: boolean; cropAspect?: number }>();
const emit = defineEmits(['update:modelValue']);
const auth = useAuthStore();
const headers = computed(() => ({ Authorization: `Bearer ${auth.token}` }));
const uploadAction = computed(() => `${getApiBaseUrl().replace(/\/$/, '')}/upload`);
const uploadEndpoint = '/upload';
const displayUrl = computed(() => resolveAssetUrl(props.modelValue) as any);

// UI & state
const rootRef = ref<HTMLElement|null>(null);
const uploadRef = ref<any>(null);
const fileInput = ref<HTMLInputElement|null>(null);
const isDragging = ref(false);
const progress = ref(0);
const showUrlInput = ref(false);
const urlToImport = ref('');

// Cropper state & metrics
const showCropper = ref(false);
const cropperImgRef = ref<HTMLImageElement | null>(null);
const cropperWrapRef = ref<HTMLElement | null>(null);
let cropper: Cropper | null = null;
const tempImageUrl = ref<string>('');
let tempFileName = '';
const uploading = ref(false);
const zoomRatio = ref(1);
const rotateDeg = ref(0);
const aspect = ref<'free'|'1:1'|'4:3'|'16:9'|'3:2'>('free');
const cropWidth = ref(0);
const cropHeight = ref(0);
const previewUrl = ref('');
const previewRef = ref<HTMLElement|null>(null);
const exportQuality = ref(0.92);
const scaleX = ref(1);
const scaleY = ref(1);

watch(showCropper, (val) => {
  if (!val) {
    clearPreviewTimer();
    previewUrl.value = '';
  }
});

function destroyCropper(){
  if (cropper){
    try{ if (typeof (cropper as any).destroy === 'function') (cropper as any).destroy(); }catch{}
    cropper = null;
  }
  clearPreviewTimer();
  if (tempImageUrl.value){
    if (tempImageUrl.value.startsWith('blob:')) {
      try { URL.revokeObjectURL(tempImageUrl.value); } catch {}
    }
    tempImageUrl.value = '';
  }
  previewUrl.value = '';
}

function onSuccess(res: any){
  if (res?.success && res?.data?.url){
    emit('update:modelValue', res.data.url);
    try { ElMessage.success('上传成功'); } catch {}
  } else {
    const msg = res?.message || '上传失败';
    try { ElMessage.error(msg); } catch {}
  }
}
function onError(err: any){
  const msg = err?.response?.data?.message || err?.message || '上传失败';
  try { ElMessage.error(msg); } catch {}
}

function beforeUpload(file: File){
  const ok = file.size < 5*1024*1024;
  if (!ok) { try { ElMessage.error('图片不能超过 5MB'); } catch {} }
  return ok;
}

// When cropping is enabled, intercept default upload
function handleFileChange(fileInfo: any){
  const file = fileInfo?.raw as File;
  handleNewFile(file);
  return false;
}

async function handleNewFile(file: File){
  isDragging.value = false;
  if (!beforeUpload(file)) return;
  if (props.enableCrop === false){
    await uploadBlobOrFile(file, file.name || 'image.jpg');
    return;
  }
  tempFileName = file.name || 'image.jpg';
  tempImageUrl.value = URL.createObjectURL(file);
  showCropper.value = true;
}

function onDialogOpened(){
  nextTick(() => {
    const img = cropperImgRef.value;
    const wrap = cropperWrapRef.value as any;
    if (!img) return;
    const init = () => {
      if (cropper && typeof (cropper as any).destroy === 'function') { try{ (cropper as any).destroy(); }catch{} }
      cropper = new Cropper(img, {
        // 可见可调的裁剪框 + 网格引导
        dragMode: 'crop',
        aspectRatio: typeof props.cropAspect === 'number' ? props.cropAspect : NaN,
        viewMode: 1,
        minContainerWidth: 600,
        minContainerHeight: 420,
        minCropBoxWidth: 64,
        minCropBoxHeight: 64,
        autoCrop: true,
        autoCropArea: 0.8,
        cropBoxMovable: true,
        cropBoxResizable: true,
        guides: true,
        background: true,
        movable: true,
        zoomOnWheel: true,
        responsive: true,
        restore: true,
        center: true,
        highlight: true,
        toggleDragModeOnDblclick: false,
        checkCrossOrigin: false,
        checkOrientation: false,
        modal: true,
        wheelZoomRatio: 0.15,
        crop(){ updateMetrics(); schedulePreview(); },
        zoom(){ updateMetrics(); schedulePreview(); },
        ready(){
          try {
            console.log('[UploadImage] cropper ready')
            // 使用默认 autoCropArea 布局，避免复杂缩放干扰
            (cropper as any).setDragMode?.('crop');
            (cropper as any).crop?.();
            // 初始指标与预览
            updateMetrics();
            schedulePreview();
            // 若初始仍为 0×0，再补一次兜底
            setTimeout(() => initCropBoxWithRetry(0), 80);
          } catch {}
        },
        built(){
          try{
            const container = (cropper as any).getContainerData?.();
            if (container){
              const size = Math.max(256, Math.min(container.width, container.height) * 0.6);
              const left = (container.width - size)/2;
              const top = (container.height - size)/2;
              (cropper as any).setCropBoxData?.({ width: size, height: size, left, top });
              (cropper as any).crop?.();
              updateMetrics();
              schedulePreview();
              setTimeout(()=>{ updateMetrics(); schedulePreview(); }, 60);
            }
          }catch{}
        }
      });
      window.addEventListener('keydown', onCropKeys);
    };
    const kickoff = () => { if ((img as any).complete) init(); else { (img as any).onload = init; } };
    // 等对话框布局稳定再初始化
    const startWhenReady = () => {
      const rect = wrap?.getBoundingClientRect?.();
      if (rect && rect.width > 10 && rect.height > 10){
        setTimeout(kickoff, 160);
      } else {
        requestAnimationFrame(startWhenReady);
      }
    };
    requestAnimationFrame(startWhenReady);
  });
}

function onCropperClosed(){
  destroyCropper();
  window.removeEventListener('keydown', onCropKeys);
}

function cancelCrop(){ clearPreviewTimer(); destroyCropper(); showCropper.value = false; }

async function confirmCrop(){
  if (!cropper) return;
  uploading.value = true;
  try{
    const canvas = (cropper as any).getCroppedCanvas ? (cropper as any).getCroppedCanvas({ fillColor: '#fff', imageSmoothingEnabled: true, imageSmoothingQuality: 'high' }) : null;
    if (!canvas || !(canvas as any).toDataURL || !canvas.width || !canvas.height){
      // 回退：直接上传原图，避免阻断
      try { console.warn('[UploadImage] empty canvas, fallback to original file'); ElMessage.info('未裁剪，已直接上传原图'); } catch {}
      const resp = await fetch(tempImageUrl.value);
      const origBlob = await resp.blob();
      await uploadBlobOrFile(origBlob, tempFileName || 'image.jpg');
      uploading.value = false; clearPreviewTimer(); destroyCropper(); showCropper.value = false; return;
    }
    const canvasToBlob = (cv: HTMLCanvasElement, type = 'image/jpeg', quality = 0.92) => new Promise<Blob>((resolve, reject) => {
      try{
        if ((cv as any).toBlob){
          (cv as any).toBlob((b: Blob) => b ? resolve(b) : reject(new Error('裁剪失败')), type, quality);
        } else {
          const dataUrl = cv.toDataURL(type, quality);
          const arr = dataUrl.split(',');
          const mime = (arr[0].match(/:(.*?);/) || [,'image/jpeg'])[1];
          const bstr = atob(arr[1]);
          let n = bstr.length; const u8 = new Uint8Array(n);
          while (n--) u8[n] = bstr.charCodeAt(n);
          resolve(new Blob([u8], { type: mime }));
        }
      }catch(e){ reject(e as any); }
    });
    const blob: Blob = await canvasToBlob(canvas as HTMLCanvasElement, 'image/jpeg', exportQuality.value);
    const formData = new FormData();
    formData.append('file', blob, tempFileName.replace(/\.[^.]+$/, '') + '.jpg');
    progress.value = 0;
    const res = await http.post(uploadEndpoint, formData, {
      onUploadProgress: (e:any)=>{ try{ if(e?.total){ progress.value = Math.round(e.loaded*100/e.total); } }catch{} }
    });
    if (res?.data?.success && res?.data?.data?.url){
      emit('update:modelValue', res.data.data.url);
      try { ElMessage.success('上传成功'); } catch {}
    } else {
      const msg = res?.data?.message || '上传失败';
      try { ElMessage.error(msg); } catch {}
    }
  } catch(e:any){
    const msg = e?.response?.data?.message || e?.message || '上传失败';
    try { ElMessage.error(msg); } catch {}
  } finally {
    uploading.value = false; progress.value = 0; clearPreviewTimer(); destroyCropper(); showCropper.value = false;
  }
}

function zoom(delta:number){ if (!cropper) return; (cropper as any).zoom?.(delta); updateMetrics(); schedulePreview(); }
function rotate(deg:number){ if (!cropper) return; (cropper as any).rotate?.(deg); updateMetrics(); schedulePreview(); }
function reset(){ if (!cropper) return; (cropper as any).reset?.(); (cropper as any).zoomTo?.(1); aspect.value='free'; (cropper as any).setAspectRatio?.(NaN); scaleX.value=1; scaleY.value=1; (cropper as any).scaleX?.(1); (cropper as any).scaleY?.(1); updateMetrics(); schedulePreview(); }

function onZoomSlider(val:number){
  if (!cropper) return;
  const img = (cropper as any).getImageData?.();
  if (!img || !img.naturalWidth) return;
  const current = img.width / img.naturalWidth;
  const delta = val - current;
  if ((cropper as any).zoomTo){ (cropper as any).zoomTo(val); } else { (cropper as any).zoom(delta); }
  updateMetrics(); schedulePreview();
}
function onRotateSlider(val:number){ if (!cropper) return; const img = (cropper as any).getImageData?.(); const cur = (img && typeof img.rotate==='number')? img.rotate : 0; (cropper as any).rotate(val - cur); updateMetrics(); schedulePreview(); }
function flipH(){ if (!cropper) return; scaleX.value = scaleX.value>0 ? -1 : 1; (cropper as any).scaleX?.(scaleX.value); updateMetrics(); schedulePreview(); }
function flipV(){ if (!cropper) return; scaleY.value = scaleY.value>0 ? -1 : 1; (cropper as any).scaleY?.(scaleY.value); updateMetrics(); schedulePreview(); }
function setAspect(a:'free'|'1:1'|'4:3'|'16:9'|'3:2'){
  aspect.value = a;
  if (!cropper) return;
  const map:any = { 'free': NaN, '1:1': 1, '4:3': 4/3, '16:9': 16/9, '3:2': 3/2 };
  (cropper as any).setAspectRatio?.(map[a]); updateMetrics(); schedulePreview();
}
function dragMode(mode:'move'|'crop'){ if (!cropper) return; (cropper as any).setDragMode?.(mode); }
function fitToView(){ if (!cropper) return; (cropper as any).reset(); (cropper as any).zoomTo?.(1); centerCrop(); updateMetrics(); schedulePreview(); }
function fillView(){ if (!cropper) return; const c=(cropper as any).getContainerData?.(); const i=(cropper as any).getImageData?.(); if(!c||!i||!i.naturalWidth) return; const scale = Math.max(c.width/i.naturalWidth, c.height/i.naturalHeight); (cropper as any).reset(); (cropper as any).zoomTo?.(scale*1.02); centerCrop(); updateMetrics(); schedulePreview(); }
function centerCrop(){ if (!cropper) return; const c=(cropper as any).getContainerData?.(); if(!c) return; const box=(cropper as any).getCropBoxData?.(); if(!box) return; (cropper as any).setCropBoxData?.({ ...box, left: (c.width - box.width)/2, top: (c.height - box.height)/2 }); updateMetrics(); schedulePreview(); }

function chooseFile(){ try{ (uploadRef.value as any)?.$el?.querySelector('input[type=file]')?.click(); }catch{} }
function onFilePicked(e: Event){
  const input = e.target as HTMLInputElement; const f = input.files && input.files[0];
  if (f){ handleNewFile(f); input.value=''; }
}

function updateMetrics(){
  if (!cropper) return;
  try{
    const img=(cropper as any).getImageData?.(); const data=(cropper as any).getData?.();
    if (img){
      zoomRatio.value = img.naturalWidth? (img.width / img.naturalWidth) : 1;
      rotateDeg.value = (typeof img.rotate==='number')? img.rotate : 0;
      if (typeof img.scaleX === 'number') scaleX.value = img.scaleX as any;
      if (typeof img.scaleY === 'number') scaleY.value = img.scaleY as any;
    }
    if (data){
      const w = Math.round(data.width||0);
      const h = Math.round(data.height||0);
      cropWidth.value = Math.max(320, w);
      cropHeight.value = Math.max(320, h);
      // 如果原始数据为 0，强制设置一个 320x320 的裁剪框
      if (w === 0 || h === 0){
        forceCropBox();
      }
    }
  }catch{}
}
let previewTimer:any=null;
function clearPreviewTimer(){ if (previewTimer){ clearTimeout(previewTimer); previewTimer = null; } }
function schedulePreview(){
  if (!showCropper.value) return;
  clearPreviewTimer();
  previewTimer = setTimeout(() => updatePreview(), 120);
}
function updatePreview(){
  if (!cropper) { previewUrl.value=''; return; }
  if (!showCropper.value) return;
  const host = previewRef.value as HTMLElement | null;
  if (!host || !host.isConnected) {
    previewUrl.value = '';
    clearPreviewTimer();
    return;
  }
  try{
    const d=(cropper as any).getData?.();
    if (!d || !d.width || !d.height){
      // 强制兜底一个最小预览尺寸，避免 0×0
      (cropper as any).setData?.({ x: 0, y: 0, width: 256, height: 256, rotate: 0, scaleX: 1, scaleY: 1 });
      (cropper as any).setCropBoxData?.({ width: 256, height: 256 });
      (cropper as any).crop?.();
    }
    const fresh=(cropper as any).getData?.();
    if (!fresh || !fresh.width || !fresh.height){ previewUrl.value=''; return; }
    const target = 220;
    const scale=target/Math.max(fresh.width, fresh.height);
    const cv = (cropper as any).getCroppedCanvas?.({ width: Math.max(10, Math.floor(fresh.width*scale)), height: Math.max(10, Math.floor(fresh.height*scale)), fillColor:'#fff', imageSmoothingEnabled:true, imageSmoothingQuality:'high' });
    previewUrl.value = cv?.toDataURL('image/jpeg', 0.86) || '';
  }catch{ previewUrl.value=''; }
}

function onCropKeys(e: KeyboardEvent){
  if (!showCropper.value) return;
  if (e.key==='+'){ e.preventDefault(); zoom(0.1); }
  if (e.key==='-' ){ e.preventDefault(); zoom(-0.1); }
  if (e.key==='r' || e.key==='R'){ e.preventDefault(); rotate(e.key==='r'?90:-90); }
  if (e.key==='1'){ e.preventDefault(); setAspect('1:1'); }
  if (e.key==='2'){ e.preventDefault(); setAspect('4:3'); }
  if (e.key==='3'){ e.preventDefault(); setAspect('16:9'); }
  if (e.key==='0'){ e.preventDefault(); setAspect('free'); }
}

// 自检：逐项调用 Cropper API 并在控制台输出当前指标，便于现场确认
function runSelfTest(){
  if (!cropper){ try{ ElMessage.error('未初始化裁剪器'); }catch{} return; }
  console.group('[UploadImage] self-test');
  try{
    // 若仍为 0x0，先强行设定裁剪框再继续
    updateMetrics();
    if (cropWidth.value===0 || cropHeight.value===0){
      forceCropBox();
      setTimeout(()=>{ updateMetrics(); schedulePreview(); }, 100);
    }
    zoom(0.1); zoom(-0.1);
    rotate(90); rotate(-90);
    setAspect('1:1'); setAspect('free');
    flipH(); flipV(); flipH(); flipV();
    fitToView(); fillView(); centerCrop();
    updateMetrics(); schedulePreview();
    console.log('metrics', { zoomRatio: zoomRatio.value, rotateDeg: rotateDeg.value, crop: { w: cropWidth.value, h: cropHeight.value } });
    console.log('preview', !!previewUrl.value, previewRef.value);
    try{ ElMessage.success('自检完成，请查看控制台日志'); }catch{}
  } catch(e){ console.error('self-test error', e); try{ ElMessage.error('自检失败'); }catch{} }
  console.groupEnd();
}

function forceCropBox(){
  if (!cropper) return;
  try{
    const container = (cropper as any).getContainerData?.();
    if (!container) return;
    
    // 强制设置一个 320x320 的裁剪框，居中显示
    const size = 320;
    const left = Math.max(0, (container.width - size) / 2);
    const top = Math.max(0, (container.height - size) / 2);
    
    // 多次尝试设置，确保成功
    for (let i = 0; i < 3; i++) {
      (cropper as any).setCropBoxData?.({ width: size, height: size, left, top });
      (cropper as any).crop?.();
      setTimeout(() => {
        (cropper as any).setCropBoxData?.({ width: size, height: size, left, top });
        (cropper as any).crop?.();
        updateMetrics();
        schedulePreview();
      }, 50 * (i + 1));
    }
    
    // 最终兜底
    setTimeout(() => {
      updateMetrics();
      schedulePreview();
      try{ ElMessage.success('已强制设置裁剪框'); }catch{}
    }, 200);
  } catch(e) {
    console.error('force crop box error', e);
    try{ ElMessage.error('强制设置失败'); }catch{}
  }
}

onBeforeUnmount(() => {
  clearPreviewTimer();
  destroyCropper();
});

// 多帧重试设置裁剪框（避免 0x0）
function initCropBoxWithRetry(attempt: number){
  if (!cropper) return;
  const maxAttempts = 12;
  try{
    if (!showCropper.value) return;
    const container = (cropper as any).getContainerData?.();
    const canvas = (cropper as any).getCanvasData?.();
    const image = (cropper as any).getImageData?.();
    const cW = container?.width || 0; const cH = container?.height || 0;
    const cvW = canvas?.width || 0; const cvH = canvas?.height || 0;
    const base = (cvW>0 && cvH>0) ? Math.min(cvW, cvH) : Math.min(cW, cH);
    const sq = Math.max(256, base * 0.8);
    const left = (canvas?.left!=null && cvW>0) ? canvas.left + (cvW - sq)/2 : (cW - sq)/2;
    const top = (canvas?.top!=null && cvH>0) ? canvas.top + (cvH - sq)/2 : (cH - sq)/2;
    // 保持当前状态，不主动清空，避免把初始裁剪框清零
    // 优先 setData（基于图片坐标系），若失败再回退 setCropBoxData
    try{
      if (image && image.naturalWidth && image.naturalHeight){
        const imgBase = Math.max(48, Math.min(image.naturalWidth, image.naturalHeight) * 0.5);
        const ix = (image.naturalWidth - imgBase)/2;
        const iy = (image.naturalHeight - imgBase)/2;
        (cropper as any).setData?.({ x: ix, y: iy, width: imgBase, height: imgBase, rotate: 0, scaleX: 1, scaleY: 1 });
      } else {
        (cropper as any).setData?.({ x: Math.max(0, left), y: Math.max(0, top), width: sq, height: sq, rotate: 0, scaleX: 1, scaleY: 1 });
      }
    }
    catch{}
    (cropper as any).setCropBoxData?.({ width: sq, height: sq, left, top });
    // 兜底：若指标仍为 0，则直接强制设置一个 256×256 的裁剪框
    (cropper as any).crop?.();
    updateMetrics();
    if (cropWidth.value===0 || cropHeight.value===0){
      if (attempt<maxAttempts){
        requestAnimationFrame(()=> initCropBoxWithRetry(attempt+1));
      } else {
        (cropper as any).setData?.({ x: 0, y: 0, width: 256, height: 256, rotate: 0, scaleX: 1, scaleY: 1 });
        (cropper as any).setCropBoxData?.({ width: 256, height: 256, left: (cW-256)/2, top: (cH-256)/2 });
        (cropper as any).crop?.();
        updateMetrics();
        schedulePreview();
      }
    } else {
      schedulePreview();
    }
  }catch{
    if (attempt<maxAttempts) requestAnimationFrame(()=> initCropBoxWithRetry(attempt+1));
  }
}

// 额外交互：从链接导入、粘贴、编辑现有图、复制/清除
async function importByUrl(){
  const url = (urlToImport.value||'').trim(); if (!url) return;
  try{
    const resp = await fetch(url, { mode: 'cors' });
    const blob = await resp.blob();
    const name = (url.split('/').pop()||'image').split('?')[0] || 'image.jpg';
    await handleNewFile(new File([blob], name, { type: blob.type||'image/jpeg' }));
    showUrlInput.value = false; urlToImport.value='';
  }catch(e){ try{ ElMessage.error('链接获取失败'); }catch{} }
}

async function uploadBlobOrFile(fileOrBlob: Blob|File, filename: string){
  uploading.value = true; progress.value = 0;
  try{
    const fd = new FormData(); fd.append('file', fileOrBlob, filename||'image.jpg');
    const res = await http.post(uploadEndpoint, fd, {
      onUploadProgress: (e:any)=>{ try{ if(e?.total){ progress.value = Math.round(e.loaded*100/e.total); } }catch{} }
    });
    if (res?.data?.success && res?.data?.data?.url){ emit('update:modelValue', res.data.data.url); try{ ElMessage.success('上传成功'); }catch{} }
    else { const msg = res?.data?.message || '上传失败'; try{ ElMessage.error(msg); }catch{} }
  } finally { uploading.value=false; setTimeout(()=>{ progress.value=0; }, 400); }
}

function onPaste(e: ClipboardEvent){
  const items = e.clipboardData?.items || []; if (!items.length) return;
  for (const it of items){ if (it.type && it.type.startsWith('image/')){ const file = it.getAsFile(); if (file){ e.preventDefault(); handleNewFile(file); return; } } }
}

async function editCurrent(){
  if (!displayUrl.value) return;
  const current = displayUrl.value as string;
  tempFileName = (current.split('/').pop()||'image.jpg').split('?')[0];
  try {
    const resp = await fetch(current, { credentials: 'include' });
    if (resp.ok) {
      const blob = await resp.blob();
      tempImageUrl.value = URL.createObjectURL(blob);
    } else {
      tempImageUrl.value = current;
    }
  } catch {
    tempImageUrl.value = current;
  }
  showCropper.value = true;
}

async function copyUrl(){ try{ await navigator.clipboard.writeText(displayUrl.value as any); ElMessage.success('已复制'); }catch{}}
function clearImage(){ emit('update:modelValue', '' as any); }
</script>

<style scoped>
.preview { position: relative; width: 160px; height: 120px; border-radius: 8px; overflow: hidden; border: 1px solid #e5e7eb; }
.preview img{ width: 100%; height: 100%; object-fit: cover; display: block; }
.mask{ position: absolute; inset: 0; display: flex; align-items: center; justify-content: center; background: rgba(0,0,0,0.45); opacity: 0; transition: opacity .2s; }
.preview:hover .mask{ opacity: 1; }
.progress{ position:absolute; left:0; right:0; bottom:0; height:3px; background: rgba(0,0,0,.1); }
.progress .bar{ height:100%; background: linear-gradient(90deg, #60a5fa, #2563eb); transition: width .2s; }
.dropzone{ width: 220px; height: 150px; border: 1px dashed #cbd5e1; border-radius: 8px; display:flex; flex-direction:column; align-items:center; justify-content:center; gap:6px; color:#64748b; }
.dropzone.dragging{ border-color:#2563eb; background: #eff6ff; }
.dropzone .icon{ font-size:22px; }
.dropzone .title{ font-size:14px; color:#334155; }
.dropzone .hint{ font-size:12px; color:#94a3b8; }
.dropzone .link a{ font-size:12px; color:#2563eb; }

.cropper-layout{ display:flex; gap:16px; align-items:stretch; }
.preview-pane{ width: 260px; border-left:1px solid #e5e7eb; padding-left:16px; display:flex; flex-direction:column; }
.preview-title{ font-size:12px; color:#64748b; margin-bottom:6px; }
.preview-box{ width: 100%; aspect-ratio: 1 / 1; background: repeating-conic-gradient(#f1f5f9 0% 25%, #e2e8f0 0% 50%) 50% / 20px 20px; border:1px solid #e5e7eb; border-radius:12px; overflow:hidden; position:relative; }
.preview-fallback{ position:absolute; inset:0; object-fit:contain; width:100%; height:100%; }
.preview-hint{ margin-top:6px; font-size:12px; color:#94a3b8; }

.cropper-wrap{ position: relative; width: 100%; height: 70vh; min-height: 460px; overflow: hidden; background:#0b0b0b; }
.cropper-wrap img{ max-width: 100%; max-height: 100%; width: 100%; height: auto; display: block; }
/* 固定透明取景框（强调边框） */
::deep(.cropper-view-box){ outline: 2px solid rgba(37,99,235,.95); box-shadow: 0 0 0 1px rgba(255,255,255,.6) inset, 0 0 0 9999px rgba(0,0,0,.35); }
::deep(.cropper-face){ background: rgba(255,255,255,.06) !important; }
/* 内联必要的 Cropper 样式，保证交互可用 */
::deep(.cropper-container){ direction:ltr; font-size:0; line-height:0; position:relative; -ms-touch-action:none; touch-action:none; }
::deep(.cropper-container img){ display:block; max-width:none; image-orientation:0deg; }
::deep(.cropper-canvas), :deep(.cropper-crop-box), :deep(.cropper-drag-box), :deep(.cropper-modal), :deep(.cropper-wrap-box){ position:absolute; top:0; left:0; right:0; bottom:0; }
::deep(.cropper-drag-box){ background-color:rgba(0,0,0,0); }
::deep(.cropper-modal){ background-color:rgba(0,0,0,.6); opacity:1; }
::deep(.cropper-crop-box){ outline:0; }
.toolbar{ margin-top: 10px; display: flex; gap: 8px; }
.pro-toolbar{ flex-wrap: wrap; align-items:center; margin-bottom: 8px; }
.pro-toolbar .group{ display:flex; align-items:center; gap:8px; margin-right: 12px; }
.pro-toolbar .label{ font-size:12px; color:#6b7280; }
.pro-toolbar .metric{ font-size:12px; color:#64748b; }
.pro-toolbar .spacer{ flex:1; }
/* 显示边线与拖拽点 */
::deep(.cropper-line){ background-color: rgba(37,99,235,.95); }
::deep(.cropper-line.e), :deep(.cropper-line.w){ width: 2px; }
::deep(.cropper-line.n), :deep(.cropper-line.s){ height: 2px; }
::deep(.cropper-point){ width: 8px; height: 8px; background-color: #fff; border: 2px solid rgba(37,99,235,.95); border-radius: 50%; opacity: .98; }
/* 对话框 body 显示完整内容 */
::deep(.el-dialog__body){ overflow: visible; }
</style>
