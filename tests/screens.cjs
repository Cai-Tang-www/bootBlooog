const testPassword=process.env.BLOG_TEST_PASSWORD
if(!testPassword||process.env.BLOG_TEST_COPY!=='yes')throw Error('请确认独立测试库并设置 BLOG_TEST_COPY 和 BLOG_TEST_PASSWORD')
// 在 verify.cjs 生成演示数据后运行。使用本机 Edge 对原前端进行验收。
const {chromium}=require('playwright-core')
const fs=require('node:fs')
const assert=require('node:assert/strict')
const {id,title}=JSON.parse(fs.readFileSync('.work/demo.json'))
const baseURL='http://127.0.0.1:5173'
const errors=[],passed=[]
async function main(){
 const browser=await chromium.launch({channel:'msedge',headless:true})
 try{
 const p=await browser.newPage({baseURL,viewport:{width:1440,height:900}})
 p.setDefaultTimeout(8500)
 p.on('pageerror',e=>{errors.push(e.message);console.log('JS',e.message)})
 p.on('response',r=>{if(r.status()>=400&&r.url().includes('/api/')) console.log('HTTP',r.status(),r.url())})
 const text=s=>p.getByText(s,{exact:true}).first()
 const go=async path=>{await p.goto(path);await p.waitForLoadState('networkidle')}
 const shot=async name=>{
    await p.waitForTimeout(450)
    const mask=name==='09-users'?[p.locator('.el-table__body td:nth-child(3) .cell')]:[]
    await p.screenshot({mask,maskColor:'#bac6d2',path:'docs/screens/'+name+'.png',animations:'disabled'})
    console.log('截图',name,(await p.locator('body').innerText()).slice(0,84).replaceAll('\n',' '))
    passed.push(name)
 }
 async function login(name){
   await go('/login')
   const fields=p.locator('form input')
   await fields.first().fill(name)
   await fields.nth(1).fill(testPassword)
   await p.locator('form button').first().click()
   await p.waitForURL(name==='admin'?'**/admin_Main':baseURL+'/')
 }
 await go('/')
 await shot('00-home')
 await go('/login')
 await shot('00-login')
 await login('tom')
 for(const [path,name] of [['profile','02-profile'],['favorites','03-favorites'],['history','04-history'],['inbox','11-inbox']]){
   await go('/personal/'+path)
   await shot(name)
 }
 await go('/article_comment/'+id)
 await p.getByText(/展开.*条回复/).first().click()
 await text('登录后点用户名，进入消息中心就能看到。').waitFor()
 await shot('10-thread')
 await go('/search')
 await p.getByPlaceholder('文章标题').fill('Java')
 await text('查询').click()
 await p.locator('.el-table mark').first().waitFor()
 await shot('06-search')
 await p.request.post('/api/logout')
 await login('admin')
 for(const [path,name] of [['','12-stats'],['/comments','01-comments'],['/users','09-users'],['/categories','05-catalog'],['/manage_article','07-list'],['/versions/'+id,'08-versions']]){
   await go('/admin_Main'+path)
   if(name==='05-catalog')await text('文章标签').click()
   if(name==='08-versions')await p.locator('mark').first().waitFor()
   await shot(name)
 }
 await go('/admin_Main/manage_article')
 await p.locator('.el-table__body tr').filter({hasText:title}).getByText('编辑').click()
 await p.locator('iframe.tox-edit-area__iframe').waitFor()
 await p.waitForTimeout(800)
 assert.equal(await p.getByPlaceholder('请输入文章标题（必须）').inputValue(),title)
 await shot('07-editor')
 await text('预览').click()
 await p.locator('.el-dialog h2').waitFor()
 await shot('07-preview')
 if(process.env.BLOG_TEST_COPY==='yes'){
   await go('/admin_Main/publish_article')
   await p.getByPlaceholder('请输入文章标题（必须）').fill('课程笔记 · 自动保存演示')
   await p.frameLocator('iframe.tox-edit-area__iframe').locator('body').fill('这段内容由原 TinyMCE 编辑器输入，等待草稿自动保存。')
   await p.getByText(/自动保存于/).waitFor({timeout:27000})
   await shot('07-autosave')
 }
 assert.deepEqual(errors,[])
 fs.writeFileSync('docs/页面验证.txt',new Date().toLocaleString('zh-CN')+' Edge 1440 × 900\n'+passed.join('\n')+'\n未捕获 JavaScript 异常数 '+errors.length)
 }finally{await browser.close()}
}
main().catch(e=>{console.error(e);process.exitCode=1})
