let categories=[], careers=[], user=null;
const $=id=>document.getElementById(id);
const esc=s=>String(s??'').replace(/[&<>"']/g,c=>({'&':'&amp;','<':'&lt;','>':'&gt;','"':'&quot;',"'":'&#39;'}[c]));
async function api(url,opts={}){ const r=await fetch(url,{headers:{'Content-Type':'application/json'},credentials:'same-origin',...opts});
  if(!r.ok){ let t=await r.text(); try{t=JSON.parse(t).detail||t}catch{} throw new Error(t||r.status); }
  return r.status===204?null:r.json(); }
function show(v){ document.querySelectorAll('.view').forEach(s=>s.hidden=s.id!=='view-'+v);
  window.scrollTo(0,0);
  if(v==='saved') loadSaved().catch(e=>$('savedGrid').innerHTML=`<p class="err">${esc(e.message)} — please login first.</p>`);
  if(v==='admin') loadAdmin().catch(e=>alert(e.message));
}
document.querySelectorAll('[data-view]').forEach(a=>a.addEventListener('click',e=>{e.preventDefault();show(a.dataset.view);}));

function careerCard(c){ return `<article class="card ccard" onclick="openDetail(${c.id})"><span class="badge">${esc(c.categoryName)}</span><h3>${esc(c.title)}</h3><p>${esc((c.description||'').slice(0,130))}…</p><b>View details →</b></article>`; }
function renderCareers(list,target){ $(target).innerHTML=list.length?list.map(careerCard).join(''):'<p>No careers found.</p>'; }
function renderCategories(){
  $('categoryCards').innerHTML=categories.map(c=>`<article class="card ccard" onclick="filterCategory(${c.id})"><h3>${esc(c.name)}</h3><p>${esc(c.description)}</p><b>Explore →</b></article>`).join('');
  $('categoryFilter').innerHTML='<option value="">All categories</option>'+categories.map(c=>`<option value="${c.id}">${esc(c.name)}</option>`).join('');
  $('cCategoryId').innerHTML=categories.map(c=>`<option value="${c.id}">${esc(c.name)}</option>`).join('');
}
function filterCategory(id){ $('categoryFilter').value=id; show('careers'); loadCareers(); }
async function loadCareers(){
  const q=($('searchInput').value||'').trim(), cat=$('categoryFilter').value;
  const p=new URLSearchParams(); if(cat)p.set('categoryId',cat); if(q)p.set('q',q);
  careers=await api('/api/careers?'+p); renderCareers(careers,'careerGrid'); renderCareers(careers,'homeCareers');
  $('coCareerId').innerHTML=careers.map(c=>`<option value="${c.id}">${esc(c.title)}</option>`).join('');
}
async function loadAllCareers(){ careers=await api('/api/careers'); }
$('searchBtn').onclick=loadCareers;
$('homeSearchBtn').onclick=()=>{ $('searchInput').value=$('homeSearch').value; show('careers'); loadCareers(); };
$('homeSearch').addEventListener('keydown',e=>{if(e.key==='Enter')$('homeSearchBtn').click();});

async function openDetail(id){
  const c=await api('/api/careers/'+id); const courses=await api('/api/courses?careerId='+id);
  $('detailBox').innerHTML=`<span class="badge">${esc(c.categoryName)}</span><h1>${esc(c.title)}</h1>
  <p>${esc(c.description)}</p>
  <h3>Required skills</h3><p>${esc(c.skills)}</p>
  <h3>Qualifications</h3><p>${esc(c.qualifications)}</p>
  <h3>Training routes</h3><p>${esc(c.trainingRoutes)}</p>
  <h3>Salary / outlook</h3><p>${esc(c.salaryOutlook)}</p>
  <h3>Related courses</h3>${courses.length?'<ul>'+courses.map(x=>`<li><b>${esc(x.name)}</b> — ${esc(x.provider)}, ${esc(x.duration)}<br><span class="muted">${esc(x.description)}</span></li>`).join('')+'</ul>':'<p>No courses linked yet.</p>'}
  <button class="btn" onclick="saveCareer(${c.id})">♥ Save this career</button>`;
  show('detail');
}
async function saveCareer(id){ try{ await api('/api/saved',{method:'POST',body:JSON.stringify({careerId:id})}); alert('Saved! Open “Saved & Compare”.'); }catch(e){ alert(e.message); show('login'); } }

async function loadSaved(){
  const list=await api('/api/saved');
  $('savedGrid').innerHTML=list.length?list.map(c=>`<article class="card"><span class="badge">${esc(c.categoryName)}</span><h3>${esc(c.title)}</h3><p>${esc((c.description||'').slice(0,110))}…</p>
    <button class="smallbtn" onclick="openDetail(${c.id})">Details</button><button class="smallbtn danger" onclick="unsave(${c.id})">Remove</button>
    <label style="display:block;margin-top:8px"><input type="checkbox" class="cmp" value="${c.id}" style="width:auto"> Compare</label></article>`).join(''):'<p>No saved careers yet. Open a career and click “Save this career”.</p>';
  $('compareBox').innerHTML='';
}
async function unsave(id){ await api('/api/saved/'+id,{method:'DELETE'}); loadSaved(); }
$('compareBtn').onclick=()=>{
  const ids=[...document.querySelectorAll('.cmp:checked')].map(x=>+x.value);
  if(ids.length!==2){ alert('Select exactly 2 careers to compare.'); return; }
  const a=careers.find(c=>c.id===ids[0]), b=careers.find(c=>c.id===ids[1]);
  const row=(k,x,y)=>`<tr><th>${k}</th><td>${esc(x)}</td><td>${esc(y)}</td></tr>`;
  $('compareBox').innerHTML=`<h2>Comparison</h2><table><tr><th></th><th>${esc(a.title)}</th><th>${esc(b.title)}</th></tr>
   ${row('Category',a.categoryName,b.categoryName)}${row('Description',a.description,b.description)}${row('Skills',a.skills,b.skills)}${row('Qualifications',a.qualifications,b.qualifications)}${row('Training routes',a.trainingRoutes,b.trainingRoutes)}${row('Salary / outlook',a.salaryOutlook,b.salaryOutlook)}</table>`;
};

/* Questionnaire */
const QUESTIONS=[
 {q:"Which sounds most fun on a free afternoon?",o:[["Building an app or a game","Technology"],["Helping someone recover from illness","Healthcare"],["Planning a shop / business idea","Business"],["Drawing, filming or designing something","Creative"]]},
 {q:"Which school subject do you enjoy most?",o:[["Computers / Maths","Technology"],["Biology","Healthcare"],["Commerce / Economics","Business"],["Art / Literature","Creative"]]},
 {q:"What kind of work environment appeals to you?",o:[["Working with gadgets and machines","Engineering"],["A hospital or clinic helping patients","Healthcare"],["An office running projects and teams","Business"],["A studio creating media","Creative"]]},
 {q:"You have a problem to solve. You first…",o:[["Break it into data and patterns","Technology"],["Ask how it affects people involved","Education"],["Check costs and benefits","Business"],["Imagine a creative solution","Creative"]]},
 {q:"Which praise would you like most?",o:[["“You built something that works”","Engineering"],["“You really helped me feel better”","Healthcare"],["“You grew our sales”","Business"],["“Your work looks amazing”","Creative"]]},
 {q:"A new technology appears. You…",o:[["Try building something with it","Technology"],["Think how it could help patients / learners","Education"],["Think how companies could use it","Business"],["Make content about it","Creative"]]},
 {q:"Which activity could you do for hours?",o:[["Coding / puzzles / electronics","Engineering"],["Caring for / teaching people","Education"],["Organising events and money","Business"],["Designing or editing videos","Creative"]]},
 {q:"Pick a dream team project:",o:[["A robot or smart device","Engineering"],["A health-awareness campaign","Healthcare"],["A startup business plan","Business"],["An animated short film","Creative"]]}
];
function renderQuiz(){ $('quizBox').innerHTML=QUESTIONS.map((x,i)=>`<fieldset class="card"><legend><b>Q${i+1}. ${esc(x.q)}</b></legend>${x.o.map((o,j)=>`<label class="quizopt"><input type="radio" name="q${i}" value="${esc(o[1])}" style="width:auto"> ${esc(o[0])}</label>`).join('')}</fieldset>`).join(''); }
const MAPCAT={Technology:'Technology & Engineering',Engineering:'Technology & Engineering',Healthcare:'Healthcare',Business:'Business & Finance',Creative:'Creative Arts',Education:'Education'};
$('quizForm').addEventListener('submit',async e=>{ e.preventDefault();
  const scores={}; for(let i=0;i<8;i++){ const v=document.querySelector(`input[name=q${i}]:checked`); if(!v){alert('Please answer Q'+(i+1));return;} scores[v.value]=(scores[v.value]||0)+1; }
  const top=[]; const used=new Set(); for(const [cat,n] of Object.entries(scores).sort((a,b)=>b[1]-a[1])){ if(used.has(MAPCAT[cat])) continue; used.add(MAPCAT[cat]); top.push([cat,n]); if(top.length===3) break; }
  if(!careers.length) await loadAllCareers();
  $('quizResult').innerHTML='<h2>Your top 3 suggested career areas</h2>'+top.map(([cat,n],i)=>{
    const related=careers.filter(c=>c.categoryName===MAPCAT[cat]);
    return `<div class="card"><h3>#${i+1} ${esc(cat)} <span class="badge">${n} point${n>1?'s':''}</span></h3>${related.length?related.map(c=>`<button class="smallbtn" onclick="openDetail(${c.id})">${esc(c.title)}</button>`).join(''):'<p>No careers listed yet.</p>'}</div>`;}).join('');
  $('quizResult').scrollIntoView({behavior:'smooth'});
});

/* Auth */
function renderUser(){
  $('adminLink').style.display=user&&user.role==='ADMIN'?'':'none';
  $('authArea').innerHTML=user?`${esc(user.username)} (${esc(user.role)}) <a href="#" id="logoutLink">Logout</a>`:'<a href="#" data-view="login">Login / Register</a>';
  const l=$('logoutLink'); if(l) l.onclick=async e=>{e.preventDefault(); await api('/api/auth/logout',{method:'POST'}); user=null; renderUser(); show('home');};
  const a=$('authArea').querySelector('[data-view]'); if(a) a.onclick=e=>{e.preventDefault();show('login');};
  if(user){ $('apptName').value=user.name||''; $('apptEmail').value=user.email||''; }
}
$('loginForm').addEventListener('submit',async e=>{e.preventDefault(); try{ user=await api('/api/auth/login',{method:'POST',body:JSON.stringify({username:$('loginUser').value,password:$('loginPass').value})}); renderUser(); show(user.role==='ADMIN'?'admin':'home'); }catch(err){ $('loginMsg').textContent=err.message; }});
$('registerForm').addEventListener('submit',async e=>{e.preventDefault(); try{ user=await api('/api/auth/register',{method:'POST',body:JSON.stringify({name:$('regName').value,username:$('regUser').value,email:$('regEmail').value,password:$('regPass').value})}); renderUser(); show('home'); }catch(err){ $('regMsg').textContent=err.message; }});
$('apptForm').addEventListener('submit',async e=>{e.preventDefault(); try{ await api('/api/appointments',{method:'POST',body:JSON.stringify({studentName:$('apptName').value,email:$('apptEmail').value,date:$('apptDate').value,reason:$('apptReason').value})}); $('apptMsg').textContent='Request sent! Admin/counsellor will contact you.'; e.target.reset(); }catch(err){ alert(err.message); }});

/* Admin */
async function loadAdmin(){
  if(!categories.length) categories=await api('/api/categories');
  await loadAllCareers(); renderCategories(); renderCareers(careers,'careerGrid');
  const courses=await api('/api/courses'); const anns=await api('/api/announcements'); const appts=await api('/api/appointments');
  $('adminAppts').innerHTML=appts.length?'<table><tr><th>Name</th><th>Email</th><th>Date</th><th>Reason</th><th>Status</th></tr>'+appts.map(a=>`<tr><td>${esc(a.studentName)}</td><td>${esc(a.email)}</td><td>${esc(a.date)}</td><td>${esc(a.reason)}</td><td>${esc(a.status)}</td></tr>`).join('')+'</table>':'<p>No appointment requests yet.</p>';
  $('adminCareers').innerHTML='<table><tr><th>Title</th><th>Category</th><th>Actions</th></tr>'+careers.map(c=>`<tr><td>${esc(c.title)}</td><td>${esc(c.categoryName)}</td><td><button class="smallbtn" onclick="editCareer(${c.id})">Edit</button><button class="smallbtn danger" onclick="delCareer(${c.id})">Delete</button></td></tr>`).join('')+'</table>';
  $('adminCourses').innerHTML='<table><tr><th>Course</th><th>Provider</th><th>Duration</th><th>Career ID</th><th></th></tr>'+courses.map(c=>`<tr><td>${esc(c.name)}</td><td>${esc(c.provider)}</td><td>${esc(c.duration)}</td><td>${c.careerId}</td><td><button class="smallbtn danger" onclick="del('/api/courses/${c.id}')">Delete</button></td></tr>`).join('')+'</table>';
  $('adminAnns').innerHTML=anns.map(a=>`<p class="ann"><b>${esc(a.title)}</b> — ${esc(a.message)} <button class="smallbtn danger" onclick="del('/api/announcements/${a.id}')">Delete</button></p>`).join('');
}
window.del=async url=>{ if(confirm('Delete this item?')){ await api(url,{method:'DELETE'}); loadAdmin(); loadCareers(); }};
function editCareer(id){ const c=careers.find(x=>x.id===id); if(!c)return;
  $('cId').value=c.id; $('careerFormTitle').textContent='Edit Career'; $('cTitle').value=c.title; $('cCategoryId').value=c.categoryId;
  $('cDesc').value=c.description||''; $('cSkills').value=c.skills||''; $('cQual').value=c.qualifications||''; $('cTraining').value=c.trainingRoutes||''; $('cSalary').value=c.salaryOutlook||'';
  window.scrollTo(0,0); }
window.editCareer=editCareer;
async function delCareer(id){ if(confirm('Delete this career?')){ await api('/api/careers/'+id,{method:'DELETE'}); loadAdmin(); loadCareers(); } }
window.delCareer=delCareer;
$('careerForm').addEventListener('submit',async e=>{e.preventDefault(); const id=$('cId').value;
  const body={title:$('cTitle').value,categoryId:+$('cCategoryId').value,description:$('cDesc').value,skills:$('cSkills').value,qualifications:$('cQual').value,trainingRoutes:$('cTraining').value,salaryOutlook:$('cSalary').value};
  await api(id?'/api/careers/'+id:'/api/careers',{method:id?'PUT':'POST',body:JSON.stringify(body)}); e.target.reset(); $('cId').value=''; $('careerFormTitle').textContent='Add Career'; loadAdmin(); loadCareers(); });
$('courseForm').addEventListener('submit',async e=>{e.preventDefault();
  await api('/api/courses',{method:'POST',body:JSON.stringify({name:$('coName').value,provider:$('coProvider').value,duration:$('coDuration').value,careerId:+$('coCareerId').value,description:$('coDesc').value})}); e.target.reset(); loadAdmin(); });
$('annForm').addEventListener('submit',async e=>{e.preventDefault();
  await api('/api/announcements',{method:'POST',body:JSON.stringify({title:$('aTitle').value,message:$('aMsg').value})}); e.target.reset(); loadAdmin(); loadAnns(); });
async function loadAnns(){ const a=await api('/api/announcements'); $('announcements').innerHTML=a.map(x=>`<p class="ann"><b>${esc(x.title)}</b> — ${esc(x.message)}</p>`).join(''); }

/* Init */
(async()=>{ try{
  categories=await api('/api/categories'); renderCategories(); renderQuiz(); await loadCareers(); await loadAnns();
  try{ user=await api('/api/auth/me'); }catch{} renderUser();
}catch(e){ document.body.insertAdjacentHTML('afterbegin',`<p class="err" style="padding:10px">Failed to load: ${esc(e.message)}</p>`); } })();
