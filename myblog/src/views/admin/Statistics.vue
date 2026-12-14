<script setup>
import { ref, computed } from 'vue'
import { useBlog } from '@/js/useBlog'
const { get } = useBlog()
const dates=ref([]), report=ref(), days=ref([])
const colors={visits:'#409eff',comments:'#67c23a'}
function date(d){
  return [d.getFullYear(),String(d.getMonth()+1).padStart(2,'0'),String(d.getDate()).padStart(2,'0')].join('-')
}
function recent(n){
  const d=new Date()
  dates.value=[date(new Date(d.getFullYear(),d.getMonth(),d.getDate()-n+1)),date(d)]
  load()
}
async function load(){
  const [start,end]=dates.value
  const result=await get('admin/stats',{start,end})
  const timeline=[]
  for(let d=new Date(start+'T00:00:00');date(d)<=end;d.setDate(d.getDate()+1)){
    let label=date(d)
    const point={label}
    for(const k in colors)point[k]=result[k].find(row=>row.dayKey===label)?.amount||0
    timeline.push(point)
  }
  days.value=timeline
  report.value=result
}
const maximum=computed(()=>Math.max(1,...days.value.flatMap(d=>[d.visits,d.comments])))
const x=i=>40+690*i/Math.max(1,days.value.length-1)
const y=n=>137-n/maximum.value*115
recent(7)
</script>
<template>
  <el-space wrap>
    <h4>仪表盘</h4>
    <el-button @click="recent(7)">近七天</el-button>
    <el-button @click="recent(30)">近三十天</el-button>
    <el-date-picker v-model="dates" :clearable="false" type="daterange" value-format="YYYY-MM-DD" @change="load"/>
  </el-space>
  <template v-if="report">
    <el-row :gutter="14">
      <el-col v-for="(name,k) in {articles:'当前已发布文章',users:'当前启用账号',views:'区间浏览',comments:'区间评论'}" :key="k" :span="6">
        <el-card shadow="never"><el-statistic :title="name" :value="report.summary[k]"/></el-card>
      </el-col>
    </el-row>
    <el-row :gutter="14">
      <el-col :span="16"><el-card shadow="never">
        <el-space>每日趋势 <el-tag>浏览</el-tag><el-tag type="success">评论</el-tag></el-space>
        <svg viewBox="0 0 760 170" width="100%" role="img" aria-label="每日浏览和评论折线图">
          <path d="M40 22H730 M40 137H730" stroke="#ddd"/>
          <text x="3" y="26">{{maximum}}</text><text x="10" y="140">0</text>
          <g v-for="(color,k) in colors" :key="k">
            <polyline :points="days.map((d,i)=>x(i)+','+y(d[k])).join(' ')" :stroke="color" fill="none" stroke-width="2"/>
            <circle v-for="(d,i) in days" :key="i" :cx="x(i)" :cy="y(d[k])" r="3" :fill="color"><title>{{d.label}} 浏览 {{d.visits}} 评论 {{d.comments}}</title></circle>
          </g>
          <template v-for="(d,i) in days" :key="d.label"><text v-if="i%Math.ceil(days.length/8)===0" :x="x(i)" y="159" text-anchor="middle">{{d.label.slice(5)}}</text></template>
        </svg>
      </el-card></el-col>
      <el-col :span="8"><el-card shadow="never">
        当前分类占比
        <el-scrollbar max-height="180px">
          <div v-for="c in report.categories" :key="c.id" style="margin-top:10px;font-size:14px">{{c.name}} · {{c.amount}} 篇
            <el-progress :percentage="Math.round(c.amount*100/(report.summary.articles||1))"/>
          </div>
        </el-scrollbar>
      </el-card></el-col>
    </el-row>
    <el-row :gutter="14"><el-col v-for="(label,key) in {popular:'热门文章',active:'活跃评论者',favorites:'收藏排行'}" :key="key" :span="8">
      <el-table :data="report[key]" border stripe empty-text="区间内暂无记录">
        <el-table-column prop="label" :label="label" show-overflow-tooltip/>
        <el-table-column prop="amount" label="次数" width="76"/>
      </el-table>
    </el-col></el-row>
  </template>
</template>
<style scoped>
.el-row{margin-bottom:14px}
svg text{font-size:12px;fill:#606266}
</style>
