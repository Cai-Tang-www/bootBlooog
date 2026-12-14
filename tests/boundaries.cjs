const testPassword=process.env.BLOG_TEST_PASSWORD
if(!testPassword||process.env.BLOG_TEST_COPY!=='yes')throw Error('请确认独立测试库并设置 BLOG_TEST_COPY 和 BLOG_TEST_PASSWORD')
// 使用独立副本。测试中会修改并恢复李四的演示密码。
const {request}=require('playwright-core')
const assert=require('node:assert/strict')
const fs=require('node:fs')
const ok=[]
async function connect(username,password=testPassword){
 const c=await request.newContext({baseURL:'http://127.0.0.1:5173/api/'})
 const result=await c.post('login',{form:{username,password}})
 assert.equal((await result.json()).success,true)
 return async (url,params={},data,valid=true)=>{
   const r=await c.fetch(url,{method:data===undefined?'GET':'POST',params,data})
   const response=await r.json()
   assert.equal(response.success,valid,url+' '+response.msg)
   return response.map
 }
}
async function main(){
 assert.equal(process.env.BLOG_TEST_COPY,'yes')
 const a=await connect('admin'),u=await connect('李四')
 const password=require('node:crypto').randomBytes(5).toString('hex')
 await u('user/password',{}, {old:testPassword,value:password})
 try{await connect('李四',password)}finally{await u('user/password',{}, {old:password,value:testPassword})}
 await connect('李四')
 ok.push('修改密码、新密码登录及还原登录')
 const save=async (x,valid=true)=>(await a('article/publishArticle',{type:x.id?'edit':'add',detail:true},x,valid)).data
 let row=await save({title:'状态流转验证',content:'<p>检查</p>',state:'scheduled',due:'2099-01-01 10:00:00'})
 try{
   row=await save({...row,state:'draft'})
   assert.equal(row.due,null)
   let published=await save({...row,state:'published'})
   await save({...row,content:'旧稿'},false)
   const off=await save({...published,state:'offline'})
   await u('article/selectById',{id:off.id},{},false)
   const on=await save({...off,state:'published'})
   assert.equal((await u('article/selectById',{id:on.id},{})).article.state,'published')
   ok.push('取消定时、下架、重新上架、拒绝过期版本')
   const reply=async(content,parentId)=>(await u('comment/insert',{},{articleId:on.id,content,parentId})).comment
   const root=await reply('测试评论')
   await reply('测试回复',root.id)
   await u('comment/remove',{id:root.id},{})
   const data=await a('admin/comments',{title:on.title},{page:1,rows:5})
   assert.equal(data.pageParams.total,0)
   ok.push('删除自己的主评论及下属回复')
 }finally{await a('article/deleteById',{id:row.id},{})}
 await a('admin/account',{id:1,valid:false,role:2},{},false)
 await a('admin/catalog',{tag:false,id:1,name:'默认分类',remove:true,color:'#000000'},{},false)
 ok.push('保护当前管理员与默认分类')
 const name='分组'+Date.now()
 await u('user/folder',{id:0,name,remove:false},{})
 const folder=(await u('user/folders')).data.find(f=>f.name===name)
 await u('user/folder',{id:folder.id,name:name+'新',remove:false},{})
 assert.ok((await u('user/folders')).data.some(f=>f.name===name+'新'))
 await u('user/folder',{id:folder.id,name,remove:true},{})
 ok.push('收藏夹重命名与空夹删除')
 console.log(ok)
 fs.writeFileSync('docs/补充验证.txt',ok.join('\n'))
}
main().catch(e=>{console.error(e);process.exitCode=1})
