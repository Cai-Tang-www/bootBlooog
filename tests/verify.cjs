const testPassword=process.env.BLOG_TEST_PASSWORD
if(!testPassword||process.env.BLOG_TEST_COPY!=='yes')throw Error('请确认独立测试库并设置 BLOG_TEST_COPY 和 BLOG_TEST_PASSWORD')
// 在独立数据库副本和本机服务运行。会写入演示数据，禁止指向正式库。
const assert=require('node:assert/strict')
const {request}=require('playwright-core')
const fs=require('node:fs')
const baseURL='http://127.0.0.1:5173/api/'
const pause=ms=>new Promise(r=>setTimeout(r,ms))
const dt=d=>new Date(d+8*3600000).toISOString().slice(0,19).replace('T',' ')
const log=[]
function pass(s){console.log('PASS',s);log.push(s)}
async function client(username){
  const c=await request.newContext({baseURL})
  if(username){
    const r=await c.post('login',{form:{username,password:testPassword}})
    assert.equal((await r.json()).success,true,username)
  }
  return async (path,params={},data=undefined,expected=200)=>{
    const r=await c.fetch(path,{method:data===undefined?'GET':'POST',params,data})
    assert.equal(r.status(),expected,path+' '+(await r.text()).slice(0,100))
    if(expected!==200)return
    const result=await r.json()
    assert.ok(result.success,path+' '+result.msg)
    return result.map
  }
}
async function main(){
  assert.equal(process.env.BLOG_TEST_COPY,'yes','仅可在测试副本上运行')
  const a=await client('admin'),u=await client('tom'),v=await client('李四'),g=await client()
  const page={page:1,rows:6}
  const suffix=Date.now().toString().slice(-5)
  await g('admin/users',{},page,401)
  await u('admin/users',{},page,403)
  const home=await g('article/getIndexData1',{},page)
  assert.ok(home.articles.length)
  pass('原首页、登录、游客和会员访问边界')
  const person=(await u('user/current')).data
  assert.equal(person.username,'tom')
  assert.ok(!('password' in person))
  const patch={nickname:'小汤',bio:'记录 Spring Boot 学习笔记，收藏 Java 和数据库文章。',email:'tom@example.org'}
  assert.equal((await u('user/profile',{},patch)).data.nickname,patch.nickname)
  pass('02 修改资料并重新读取')
  const users=(await a('admin/users',{q:'东方'},page)).data
  assert.equal(users.length,1)
  const target=users[0].id
  try{
    await a('admin/account',{id:target,valid:false,role:2},{})
    assert.equal((await a('admin/users',{valid:0},page)).data[0].id,target)
    await a('admin/account',{id:target,valid:true,role:1},{})
    assert.ok((await a('admin/users',{role:1},page)).data.some(r=>r.id===target))
  }finally{await a('admin/account',{id:target,valid:true,role:2},{})}
  pass('09 账号筛选、禁用、调整角色并还原')
  const change=(id,name,tag=false,remove=false)=>a('admin/catalog',{tag,id,name,remove,color:'#238078'},{})
  const catalog=async()=>(await g('article/catalog')).data
  const category='实验笔记'
  if(!(await catalog()).categories.some(c=>c.name===category))await change(0,category)
  await change(0,'临时分类'+suffix)
  const temp=(await catalog()).categories.find(c=>c.name==='临时分类'+suffix)
  await change(temp.id,'归档'+suffix)
  await change(temp.id,'归档'+suffix,false,true)
  assert.ok(!(await catalog()).categories.some(c=>c.id===temp.id))
  if(!(await catalog()).tags.some(c=>c.name==='课程实践'))await change(0,'课程实践',true)
  pass('05 分类新增、改名、删除与标签设置')
  const save=async x=>(await a('article/publishArticle',{type:x.id?'edit':'add',detail:true},x)).data
  const fetch=async id=>(await a('article/selectById',{id},{})).article
  const title='从评论到通知的处理流程 '+suffix
  const content='<h2>一次回复经过哪些步骤？</h2><p>登录后打开原文，选择要回复的评论。服务器根据评论编号查出作者，再把回复挂到同一条主评论下。</p><p>消息中心只向被回复的作者展示通知。打开通知可以回到原文。</p>'
  const first=await save({title,content:'<p>登录后在文章下方选择回复。</p>',categories:category,tags:'课程实践,Java',state:'draft'})
  const id=first.id
  await assert.rejects(g('article/selectById',{id},{}),/暂不可见/)
  const second=await save({...first,content})
  const versions=async()=>(await a('admin/versions',{id})).data
  const snapshot=(await versions())[0]
  await a('admin/note',{id:snapshot.id,note:'初稿，记录回复入口'},{})
  const restored=(await a('admin/restore',{id,version:snapshot.id,revision:second.revision},{})).data
  assert.equal(restored.content,first.content)
  assert.equal(restored.state,'draft')
  pass('08 快照、备注和恢复为草稿')
  await save({...restored,content,state:'scheduled',due:dt(Date.now()+6000)})
  for(let i=0;i<16&&(await fetch(id)).state!=='published';i++)await pause(1000)
  assert.equal((await fetch(id)).state,'published')
  assert.ok((await a('admin/logs')).data.some(r=>r.article_id===id&&r.event==='定时转发布'))
  pass('07 草稿隔离、真实到点发布及日志')
  const search=async()=> (await g('article/articleSearch',{},{
    articleCondition:{title:'服务器',body:true,tags:['Java','课程实践'],categories:category,minHits:0,order:'hits'},pageParams:page
  })).articleVOs.find(r=>r.id===id)
  assert.equal((await search()).id,id)
  pass('06 正文、标签、分类与浏览量联合筛选')
  const detail=async c=>c('article/getArticleAndFirstPageCommentByArticleId',{articleId:id},page)
  await detail(u)
  await u('user/progress',{id,value:63},{})
  assert.equal((await detail(u)).reading.progress,63)
  assert.ok((await u('user/history')).data.some(r=>r.article_id===id||r.id===id))
  await detail(v)
  await v('user/clear',{id},{})
  assert.ok(!(await v('user/history')).data.some(r=>r.id===id))
  pass('04 历史记录、进度、移除与账号隔离')
  const folders=async()=>(await u('user/folders')).data
  const folder=(await folders())[0].id
  await u('user/folder',{id:0,name:'阅读'+suffix,remove:false},{})
  const f=(await folders()).at(-1).id
  await u('user/collect',{folder:f},[id])
  await u('user/collect',{folder:f},[id])
  await u('user/collect',{folder},[id])
  assert.equal((await u('user/favorites')).data.filter(r=>r.id===id&&r.folder===folder).length,1)
  await u('user/folder',{id:f,name:'阅读'+suffix,remove:true},{})
  await u('user/collect',{folder:0},[id])
  assert.ok(!(await u('user/favorites')).data.some(r=>r.id===id))
  await u('user/collect',{folder},[id,1,2])
  pass('03 收藏夹、重复收藏、移动、取消和批量收藏')
  const comment=async(c,content,parentId)=>(await c('comment/insert',{},{articleId:id,content,parentId})).comment
  const root=await comment(u,'回复后，原来的作者在哪里看到提醒？')
  const r=await comment(v,'登录后点用户名，进入消息中心就能看到。',root.id)
  await comment(u,'看到了，点击通知还可以回到原文。',r.id)
  assert.equal((await g('comment/replies',{id:root.id,page:1})).data.length,2)
  assert.equal((await search()).commentsNum,3)
  pass('10 主评论、回复、二次回复归并和计数')
  const tmp=await comment(v,'待移除的测试记录'+suffix)
  const tmp2=await comment(v,'第二条测试记录'+suffix)
  assert.equal((await a('admin/comments',{content:'测试记录'+suffix,author:'李四'},page)).pageParams.total,2)
  await a('admin/comments/delete',{},[tmp.id,tmp2.id])
  assert.equal((await search()).commentsNum,3)
  pass('01 管理员评论筛选、分页、批删与计数同步')
  await a('admin/announce',{uid:person.id},{title:'阅读提醒',body:'课程实践分类已更新，欢迎查看新文章。'})
  const messages=(await u('user/inbox')).data
  assert.ok(messages.some(m=>m.article_id===id&&m.kind==='回复'))
  await u('user/mark',{remove:false},[messages[0].id])
  assert.ok((await u('user/unread')).data>=1)
  pass('11 回复通知、定向公告、已读和未读数')
  const day=dt(Date.now()).slice(0,10)
  const stats=(await a('admin/stats',{start:day,end:day})).data
  assert.ok(stats.summary.views>=3&&stats.summary.comments>=3&&stats.popular.length&&stats.active.length&&stats.favorites.length)
  pass('12 自选日期、浏览评论统计及三项排行')
  const empty=await save({title:'待删除',content:'测试',state:'published'})
  await a('article/deleteById',{id:empty.id},{})
  assert.equal(await fetch(empty.id),null)
  pass('原发布、修改和删除接口')
  fs.writeFileSync('.work/demo.json',JSON.stringify({id,title}))
  fs.writeFileSync('docs/接口验证.txt',new Date().toLocaleString('zh-CN')+'\n'+log.map(s=>'通过  '+s).join('\n'))
}
main().catch(e=>{console.error(e);process.exitCode=1})
