<template>
  <div class="dashboard">
    <div class="filter-bar">
      <div class="filter-group">
        <span class="filter-label">时间范围</span>
        <el-select v-model="days" size="small" style="width: 120px" @change="loadAll">
          <el-option :value="7" label="近7天" />
          <el-option :value="28" label="近28天" />
          <el-option :value="90" label="近90天" />
        </el-select>
        <span class="filter-label latest" v-if="latest">
          最新快照：概览 {{ fmtDate(latest.ga_overview) }}，渠道 {{ fmtDate(latest.ga_channels) }}，落地页 {{ fmtDate(latest.ga_content) }}，关键词 {{ fmtDate(latest.gsc_queries) }}，页面 {{ fmtDate(latest.gsc_pages) }}
        </span>
      </div>
      <div class="filter-group" v-if="isAdmin">
        <el-select v-model="ingestDays" size="small" style="width: 120px">
          <el-option :value="7" label="刷新近7天" />
          <el-option :value="28" label="刷新近28天" />
          <el-option :value="90" label="刷新近90天" />
        </el-select>
        <el-button type="primary" size="small" :loading="ingLoading" @click="triggerIngest" round>手动刷新数据</el-button>
      </div>
    </div>

    <el-alert v-if="alertMsg" :title="alertMsg" type="warning" show-icon class="mb8" />

    <el-row :gutter="16" class="kpi-row">
      <el-col :span="6">
        <el-card class="kpi-card" shadow="hover">
          <div class="kpi">
            <div class="kpi-title">近{{ days }}天 线索总量</div>
            <div class="kpi-value">{{ leadsOverview.total }}</div>
            <div class="kpi-sub">联系：{{ leadsOverview.contacts }} / 报价：{{ leadsOverview.quotes }}</div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="kpi-card" shadow="hover">
          <div class="kpi">
            <div class="kpi-title">
              Google Analytics 趋势（{{ metricLabel[selectedMetric] }} · 近{{ days }}天）
            </div>
            <div class="kpi-controls">
              <el-radio-group v-model="selectedMetric" size="small" @change="noop">
                <el-radio-button label="sessions">会话数</el-radio-button>
                <el-radio-button label="users">用户数</el-radio-button>
                <el-radio-button label="engaged_sessions">有参与会话</el-radio-button>
              </el-radio-group>
            </div>
            <div class="kpi-value">{{ displayValue }}</div>
            <div class="kpi-sub">
              跳出率：{{ formatRate(gaOverview.bounce_rate) }} · 平均时长：{{ formatDuration(gaOverview.avg_session_duration) }}
            </div>
            <div class="kpi-sub">
              <span class="delta" :class="deltaClass(wowDelta)">周环比 {{ formatSignedPercent(wowDelta) }}</span>
              <span class="delta" :class="deltaClass(dodDelta)" style="margin-left:8px">日环比 {{ formatSignedPercent(dodDelta) }}</span>
            </div>
            <MiniLineChart :data="selectedSeries" :width="220" :height="60" :showArea="true" />
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="kpi-card" shadow="hover">
          <div class="kpi">
            <div class="kpi-title">热门渠道</div>
            <div class="kpi-value">{{ (gaChannels[0]?.source) || '-' }}</div>
            <div class="kpi-sub">{{ gaChannels[0]?.medium }} · {{ gaChannels[0]?.campaign }}</div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="kpi-card" shadow="hover">
          <div class="kpi">
            <div class="kpi-title">热门落地页</div>
            <div class="kpi-value small">{{ gaContent[0]?.page || gaContent[0]?.landingPage || '-' }}</div>
            <div class="kpi-sub">会话数：{{ gaContent[0]?.sessions || 0 }}</div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="16" style="margin-top: 16px;">
      <el-col :span="12">
        <el-card shadow="never" header="Google Analytics 渠道前十（按会话数）">
          <el-table :data="gaChannels" size="small" height="320">
            <el-table-column prop="source" label="来源" width="160" />
            <el-table-column prop="medium" label="媒介" width="140" />
            <el-table-column prop="campaign" label="活动" />
            <el-table-column prop="sessions" label="会话数" width="120" align="right" />
            <el-table-column prop="users" label="用户数" width="100" align="right" />
            <el-table-column prop="conversions" label="转化数" width="120" align="right" />
          </el-table>
        </el-card>
      </el-col>
      <el-col :span="12">
        <el-card shadow="never" header="Google Analytics 落地页前十（按会话数）">
          <el-table :data="gaContent" size="small" height="320">
            <el-table-column prop="page" label="落地页" />
            <el-table-column prop="sessions" label="会话数" width="120" align="right" />
            <el-table-column prop="users" label="用户数" width="100" align="right" />
            <el-table-column prop="conversions" label="转化数" width="120" align="right" />
          </el-table>
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="16" style="margin-top: 16px;">
      <el-col :span="12">
        <el-card shadow="never" header="Google 搜索控制台 关键词前十（按点击量）">
          <el-table :data="gscQueries" size="small" height="320">
            <el-table-column prop="query" label="关键词" />
            <el-table-column prop="clicks" label="点击量" width="100" align="right" />
            <el-table-column prop="impressions" label="展示量" width="120" align="right" />
            <el-table-column prop="ctr" label="点击率" width="100" align="right" />
            <el-table-column prop="position" label="平均排名" width="120" align="right" />
          </el-table>
        </el-card>
      </el-col>
      <el-col :span="12">
        <el-card shadow="never" header="Google 搜索控制台 页面前十（按点击量）">
          <el-table :data="gscPages" size="small" height="320">
            <el-table-column prop="page" label="页面" />
            <el-table-column prop="clicks" label="点击量" width="100" align="right" />
            <el-table-column prop="impressions" label="展示量" width="120" align="right" />
            <el-table-column prop="ctr" label="点击率" width="100" align="right" />
            <el-table-column prop="position" label="平均排名" width="120" align="right" />
          </el-table>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted, computed } from 'vue';
import http from '../api/http';
import MiniLineChart from '../components/MiniLineChart.vue';
import { useAuthStore } from '../store/auth';
import { useNotifyStore } from '../store/notify';

const days = ref<number>(28);
const loadingDash = ref(false);
// 线索（本地）概览
const leadsOverview = ref<any>({ contacts: 0, quotes: 0, total: 0 });
// GA 概览与榜单
const gaOverview = ref<any>({ users: 0, sessions: 0, engaged_sessions: 0, bounce_rate: 0, engagement_rate: 0, avg_session_duration: 0, series: [] });
const gaChannels = ref<any[]>([]);
const gaContent = ref<any[]>([]);
// GSC 榜单
const gscQueries = ref<any[]>([]);
const gscPages = ref<any[]>([]);
const latest = ref<any>(null);

const ingestDays = ref<number>(28);
const ingLoading = ref(false);
const auth = useAuthStore();
const isAdmin = computed(() => !!auth.user && ['admin','super_admin'].includes(auth.user.role || ''));
const notify = useNotifyStore();

async function loadAll() {
  loadingDash.value = true;
  const d = days.value;
  const reqs = [
    http.get('/admin/dashboard/summary', { params: { days: d } }),
    http.get('/admin/analytics/ga4/snapshot/overview', { params: { days: d } }),
    http.get('/admin/analytics/ga4/snapshot/channels', { params: { days: d } }),
    http.get('/admin/analytics/ga4/snapshot/content', { params: { days: d } }),
    http.get('/admin/analytics/gsc/snapshot/queries', { params: { days: d } }),
    http.get('/admin/analytics/gsc/snapshot/pages', { params: { days: d } })
  ];
  const [r1, r2, r3, r4, r5, r6] = await Promise.allSettled(reqs);
  if (r1.status === 'fulfilled') {
    const data = (r1.value.data && r1.value.data.data) || {};
    const ov = data.overview || {};
    leadsOverview.value = { contacts: ov.contacts||0, quotes: ov.quotes||0, total: ov.total||0 };
  }
  if (r2.status === 'fulfilled') {
    gaOverview.value = (r2.value.data && r2.value.data.data) || gaOverview.value;
  }
  if (r3.status === 'fulfilled') {
    gaChannels.value = (r3.value.data && r3.value.data.data) || [];
  }
  if (r4.status === 'fulfilled') {
    // 标准化字段名：page/landingPage
    const arr = (r4.value.data && r4.value.data.data) || [];
    gaContent.value = arr.map((x:any)=> ({
      page: x.page || x.landingPage,
      users: x.users, sessions: x.sessions, conversions: x.conversions
    }));
  }
  if (r5.status === 'fulfilled') {
    gscQueries.value = (r5.value.data && r5.value.data.data) || [];
  }
  if (r6.status === 'fulfilled') {
    gscPages.value = (r6.value.data && r6.value.data.data) || [];
  }
  loadingDash.value = false;
}

async function loadLatest(){
  try{
    const res = await http.get('/admin/analytics/snapshot/latest');
    latest.value = res.data?.data || null;
  }catch{}
}

async function triggerIngest(){
  if (ingLoading.value) return;
  ingLoading.value = true;
  try{
    await http.post('/admin/analytics/ingest', null, { params: { days: ingestDays.value } });
    notify.add({ type:'success', title:`已触发刷新（近${ingestDays.value}天）` });
    await loadAll();
    await loadLatest();
  } finally {
    ingLoading.value = false;
  }
}

onMounted(async ()=>{ await loadAll(); await loadLatest(); });

const fmtDate = (d:any) => {
  if (!d) return '-';
  try{ const dt = new Date(d); return dt.toISOString().slice(0,10); }catch{return String(d);} 
};
const alertMsg = computed<string|undefined>(()=>{
  if (!latest.value) return undefined;
  const keys = ['ga_overview','ga_channels','ga_content','gsc_queries','gsc_pages'] as const;
  const tooOld = keys.filter(k => {
    const v = (latest.value as any)[k];
    if (!v) return true;
    try { const dt = new Date(v); const diff = (Date.now() - dt.getTime()) / 86400000; return diff > 2; } catch { return true; }
  });
  if (tooOld.length) return '提示：分析快照数据超过2天未更新或未配置，请前往系统设置检查并手动刷新。';
  return undefined;
});

// 格式化工具
const pct = (v:number|undefined|null) => (v||0).toLocaleString(undefined, { style: 'percent', minimumFractionDigits: 1, maximumFractionDigits: 1 });
const formatRate = (v:number|undefined|null) => {
  const n = Number(v||0);
  if (n > 1.01) return `${n.toFixed(1)}%`;
  return pct(n);
};
const formatDuration = (sec:number|undefined|null) => {
  const s = Math.floor(sec||0); const m = Math.floor(s/60); const r = s%60; return `${m}:${r.toString().padStart(2,'0')}`;
};
const selectedMetric = ref<'sessions'|'users'|'engaged_sessions'>('sessions');
const metricLabel: Record<string,string> = { sessions: '会话', users: '用户', engaged_sessions: '有参与会话' } as any;
const selectedSeries = computed<number[]>(() => {
  const s = gaOverview.value.series || [];
  return s.map((x:any)=> Number(x[selectedMetric.value]||0));
});
const displayValue = computed<number>(() => {
  const m = selectedMetric.value;
  if (m==='users') return Number(gaOverview.value.users||0);
  if (m==='engaged_sessions') return Number(gaOverview.value.engaged_sessions||0);
  return Number(gaOverview.value.sessions||0);
});

function computeWoW(series:number[], windowSize=7){
  const n = series.length; if (n < windowSize*2) return null;
  const curr = series.slice(n-windowSize).reduce((a,b)=>a+b,0);
  const prev = series.slice(n-windowSize*2, n-windowSize).reduce((a,b)=>a+b,0);
  if (prev===0) return curr>0? 1 : 0; // 避免除0
  return (curr - prev) / prev;
}
function computeDoD(series:number[]){
  const n = series.length; if (n < 2) return null;
  const curr = series[n-1]; const prev = series[n-2];
  if (prev===0) return curr>0? 1 : 0;
  return (curr - prev) / prev;
}
const wowDelta = computed<number|null>(()=> computeWoW(selectedSeries.value, 7));
const dodDelta = computed<number|null>(()=> computeDoD(selectedSeries.value));

const formatSignedPercent = (v:number|null|undefined) => {
  if (v==null) return '—';
  const pctVal = Math.abs(v).toLocaleString(undefined, { style: 'percent', minimumFractionDigits: 1, maximumFractionDigits: 1 });
  return (v>=0? '+' : '-') + pctVal.replace('%','') + '%';
};
const deltaClass = (v:number|null|undefined) => v==null? '' : (v>=0? 'up' : 'down');
const noop = () => {};
</script>

<style scoped>
.filter-bar { margin-bottom: 12px; }
.filter-bar .latest { color: var(--text-muted); font-size: 12px; margin-left: 8px; }
.dashboard .kpi-card { border-radius: var(--radius-lg); }
.dashboard .kpi-card :deep(.el-card__body){ padding: 14px 16px; }
.dashboard .kpi { display: flex; flex-direction: column; gap: 4px; }
.dashboard .kpi-title { color: #888; font-size: 12px; }
.dashboard .kpi-value { font-size: 22px; font-weight: 600; }
.dashboard .kpi-value.small { font-size: 14px; word-break: break-all; overflow: hidden; display: -webkit-box; -webkit-line-clamp: 2; -webkit-box-orient: vertical; }
.dashboard .kpi-sub { color: #666; font-size: 12px; }
.dashboard .kpi-card { transition: transform .15s ease, box-shadow .15s ease; }
.dashboard .kpi-card:hover { transform: translateY(-2px); box-shadow: var(--shadow-elevated); }
.kpi-controls { margin: 6px 0; }
.delta.up { color: #2ecc71; }
.delta.down { color: #e74c3c; }

/* Ensure top four KPI cards have consistent heights and balanced layout */
.kpi-row .el-col { display: flex; }
.kpi-row .kpi-card { flex: 1 1 auto; display: flex; height: 220px; }
.kpi-row .kpi-card :deep(.el-card__body){ display: flex; flex-direction: column; width: 100%; }
.kpi-row .kpi { flex: 1; justify-content: space-between; min-height: 0; }
</style>
