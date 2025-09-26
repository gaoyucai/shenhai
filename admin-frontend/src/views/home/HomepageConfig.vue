<template>
  <div class="table-page">
    <div class="filter-bar">
      <div class="filter-group">
        <el-select v-model="lang" size="small" style="width: 120px" @change="load" placeholder="选择语言" title="选择语言" aria-label="选择语言">
          <el-option label="中文 (zh)" value="zh" />
          <el-option label="English (en)" value="en" />
          <el-option label="Deutsch (de)" value="de" />
          <el-option label="日本語 (ja)" value="ja" />
        </el-select>
        <el-button type="primary" size="small" @click="load">拉取当前配置</el-button>
      </div>
      <div class="filter-group">
        <!-- 预览功能已移除 -->
        <el-button size="small" @click="doSave" :loading="loading.save">保存为正式配置</el-button>
      </div>
    </div>

    <div v-if="status.text" class="status-bar" :data-type="status.type">
      <span class="dot" :class="status.type"></span>
      <span>{{ status.text }}</span>
    </div>

    <el-form label-width="120px" :model="form" class="glass-card" style="padding: 16px">
      <el-divider>Hero 区块</el-divider>
      <el-form-item label="标题"><el-input v-model="form.hero_section.title" placeholder="请输入首页标题" title="首页标题" aria-label="首页标题" /></el-form-item>
      <el-form-item label="副标题"><el-input v-model="form.hero_section.subtitle" placeholder="请输入首页副标题" title="首页副标题" aria-label="首页副标题" /></el-form-item>
      <el-form-item label="背景图">
        <UploadImage v-model="form.hero_section.background_image" :enableCrop="true" :cropAspect="16/9" />
        <small class="asset-tip">未上传时将使用默认背景图</small>
      </el-form-item>

      <el-divider>自定义方案</el-divider>
      <el-form-item label="标题"><el-input v-model="form.custom_solutions.title" placeholder="请输入方案区块标题" title="方案区块标题" aria-label="方案区块标题" /></el-form-item>
      <el-form-item label="副标题"><el-input v-model="form.custom_solutions.subtitle" placeholder="请输入方案区块副标题" title="方案区块副标题" aria-label="方案区块副标题" /></el-form-item>
      <el-form-item label="按钮文案"><el-input v-model="form.custom_solutions.cta_text" placeholder="如：联系我们" title="按钮文案" aria-label="按钮文案" /></el-form-item>
      <el-form-item label="按钮链接"><el-input v-model="form.custom_solutions.cta_link" placeholder="如：/contact" title="按钮链接" aria-label="按钮链接" /></el-form-item>
      <el-form-item label="背景图">
        <UploadImage v-model="form.custom_solutions.background_image" :enableCrop="true" :cropAspect="16/9" />
        <small class="asset-tip">未上传时将使用默认背景图</small>
      </el-form-item>

      <el-divider>SEO</el-divider>
      <el-form-item label="SEO 标题"><el-input v-model="form.seo.title" placeholder="请输入 SEO 标题" title="SEO 标题" aria-label="SEO 标题" /></el-form-item>
      <el-form-item label="SEO 描述"><el-input v-model="form.seo.description" type="textarea" placeholder="请输入 SEO 描述" title="SEO 描述" aria-label="SEO 描述" /></el-form-item>

      <el-divider>公司信息（Company Assets）</el-divider>
      <el-form-item label="公司 Logo">
        <UploadImage v-model="form.company_assets.logo" :enableCrop="true" :cropAspect="1" />
        <div style="margin-top:6px;color:#999;font-size:12px;">建议上传透明背景 PNG；保存时会自动同步为白色 Logo 用于深色底部。</div>
      </el-form-item>

      <el-divider>精选类目（首页产品模块）</el-divider>
      <el-form-item label="选择类目">
        <el-select v-model="featuredSelected" multiple filterable style="width: 520px" placeholder="选择在首页展示的类目">
          <el-option v-for="opt in categoryOptions" :key="opt.slug" :label="opt.name + ' ('+opt.slug+')'" :value="opt.slug" />
        </el-select>
        <el-button size="small" style="margin-left:8px" @click="syncFeatured">同步为展示列表</el-button>
      </el-form-item>
      <div v-if="form.featured_categories?.length" style="margin: 8px 0 16px;">
        <div style="font-size:12px;color:var(--el-text-color-secondary);margin-bottom:6px;">当前展示顺序（从上到下）：</div>
        <el-table :data="form.featured_categories" size="small" style="width:100%">
          <el-table-column prop="name" label="名称" />
          <el-table-column prop="id" label="标识(slug)" width="180" />
          <el-table-column prop="homepage_order" label="排序" width="90" />
        </el-table>
      </div>

      <el-divider>页脚（Footer）</el-divider>
      <el-form-item label="公司名"><el-input v-model="form.footer.company_name" placeholder="页脚公司名" /></el-form-item>
      <el-form-item label="版权"><el-input v-model="form.footer.copyright" placeholder="如：© 2025 HallTech. All rights reserved." /></el-form-item>
    </el-form>

    
  </div>
</template>

<script setup lang="ts">
import { reactive, ref, onMounted, watch } from 'vue'
import http from '../../api/http'
import UploadImage from '../../components/UploadImage.vue'

type HomepageData = {
  hero_section: { title: string; subtitle: string; background_image?: string; cta_buttons?: any[] },
  banners?: any[],
  featured_categories?: Array<{ id: string; name: string; homepage_order?: number }>,
  custom_solutions: { title?: string; subtitle?: string; cta_text?: string; cta_link?: string; background_image?: string },
  company_assets?: { logo_text?: string; logo?: string; logo_white?: string; favicon?: string; og_image?: string },
  company_stats?: any,
  seo: { title?: string; description?: string; keywords?: string[]; canonical_url?: string },
  footer?: { company_name?: string; copyright?: string }
}

const lang = ref<'zh'|'en'|'de'|'ja'>('zh')
const form = reactive<HomepageData>({ hero_section: { title: '', subtitle: '' }, custom_solutions: {}, seo: {}, company_assets: {}, featured_categories: [], footer: {} })
const loading = reactive({ load:false, save:false })
const status = reactive<{ text: string; type: 'success'|'error'|'info' }>({ text: '', type: 'info' })
const categoryOptions = ref<Array<{ slug: string; name: string }>>([])
const featuredSelected = ref<string[]>([])

function notify(msg:string, type:'success'|'error'|'info'='info'){
  status.text = msg
  status.type = type
}

async function load(){
  loading.load = true
  const endpoint = ((http as any).defaults?.baseURL || '') + '/homepage'
  notify(`正在拉取当前配置: ${endpoint}?lang=${lang.value}`,'info')
  try{
    const res = await http.get('/homepage', { params: { lang: lang.value, include_stats: true } })
    const { data } = res
    const cfg = data?.data || {}
    Object.assign(form, { hero_section:{}, custom_solutions:{}, seo:{}, company_assets:{}, featured_categories:[], footer:{} }, cfg)
    featuredSelected.value = (form.featured_categories || []).map((c:any)=> c.id)
    // 若分类列表已加载，按 slug 回写最新名称，确保与类目联动
    refreshFeaturedNames()
    notify(`已拉取当前配置（${res.status}）`,'success')
  } catch(e:any){
    const code = e?.response?.status
    const msg = e?.response?.data?.message || e?.message || '拉取失败'
    notify(`拉取失败（${code||'ERR'}）: ${msg}`,'error')
  } finally { loading.load = false }
}

// 预览/发布已移除

async function doSave(){
  loading.save = true
  const endpoint = ((http as any).defaults?.baseURL || '') + '/homepage'
  notify(`正在保存为正式配置: ${endpoint}?lang=${lang.value}`,'info')
  try{
    // 若仅上传了 logo 而未设置 logo_white，则自动同步
    if (form.company_assets && form.company_assets.logo && !form.company_assets.logo_white){
      form.company_assets.logo_white = form.company_assets.logo
    }
    // 默认背景图回退
    if (!form.hero_section?.background_image){ form.hero_section.background_image = '/images/hero-bg.jpg' }
    if (!form.custom_solutions?.background_image){ form.custom_solutions.background_image = '/images/custom-solutions-bg.jpg' }
    const res = await http.post('/homepage', form, { params: { lang: lang.value } })
    notify(`已保存正式配置（${res.status}）`,'success')
  } catch(e:any){
    const code = e?.response?.status
    const msg = e?.response?.data?.message || e?.message || '保存失败'
    notify(`保存失败（${code||'ERR'}）: ${msg}`,'error')
  } finally { loading.save = false }
}

async function loadCategories(){
  try{
    const { data } = await http.get('/products/categories', { params: { page:1, size:200 } })
    const items = (data?.data?.content || data?.data || [])
    categoryOptions.value = items.map((x:any)=> ({ slug: x.slug || x.id, name: x.name }))
    refreshFeaturedNames()
  }catch(e){}
}

function syncFeatured(){
  const map = new Map(categoryOptions.value.map(o=> [o.slug, o.name]))
  form.featured_categories = featuredSelected.value.map((slug, idx)=> ({ id: slug, name: map.get(slug)||slug, homepage_order: idx+1 }))
}

function refreshFeaturedNames(){
  if (!form.featured_categories || !form.featured_categories.length) return
  const map = new Map(categoryOptions.value.map(o=> [o.slug, o.name]))
  form.featured_categories = form.featured_categories.map((c:any, idx:number)=> ({
    id: c.id,
    name: map.get(c.id) || c.name || c.id,
    homepage_order: c.homepage_order ?? (idx+1)
  }))
}

onMounted(()=>{ load(); loadCategories(); })

</script>