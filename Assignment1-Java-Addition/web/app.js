/*
 * CSC 20 - Browser interface for the local addition web service.
 * The same GUI works with either the Java or Python backend.
 * The API key is saved by the local backend, not inserted into client code.
 * Speech input: MediaRecorder captures four seconds of audio and POSTs it to Gemini via the backend.
 * Speech output: requests Gemini-generated WAV audio, then tries browser speechSynthesis.
 * Internet and provider quotas are required for Gemini operations.
 */
const $=id=>document.getElementById(id);
const locales={en:'en-US',es:'es-ES',fr:'fr-FR',de:'de-DE',it:'it-IT',pt:'pt-PT',hi:'hi-IN',th:'th-TH'};
let latestWords='';
const small={zero:0,one:1,two:2,three:3,four:4,five:5,six:6,seven:7,eight:8,nine:9,ten:10,eleven:11,twelve:12,thirteen:13,fourteen:14,fifteen:15,sixteen:16,seventeen:17,eighteen:18,nineteen:19};
const tens={twenty:20,thirty:30,forty:40,fifty:50,sixty:60,seventy:70,eighty:80,ninety:90};
// Parse a typed input: digits or English cardinal-number words; show an error for invalid words.
function parseNumber(raw){
 let s=raw.trim().toLowerCase();
 if(/^[+-]?\d{1,10}$/.test(s)){const n=Number(s);if(Number.isSafeInteger(n))return n;throw Error('Number too large.');}
 s=s.replace(/[,-]/g,' ').replace(/\band\b/g,' ').trim();let negative=false;
 if(s.startsWith('minus ')||s.startsWith('negative ')){negative=true;s=s.replace(/^(minus|negative) /,'');}
 if(!s)throw Error('Enter a whole number.');
 let total=0,group=0;
 for(const t of s.split(/\s+/)){
  if(Object.prototype.hasOwnProperty.call(small,t))group+=small[t];
  else if(Object.prototype.hasOwnProperty.call(tens,t))group+=tens[t];
  else if(t==='hundred'){if(!group)throw Error('Say a number before hundred.');group*=100;}
  else if(['thousand','million','billion'].includes(t)){if(!group)throw Error('Say a number before '+t);total+=group*({thousand:1e3,million:1e6,billion:1e9}[t]);group=0;}
  else throw Error('Use digits or English number words, e.g. twenty five.');
 }
 return (negative?-1:1)*(total+group);
}
const showError=m=>{$('error').textContent=m;$('error').hidden=false;};
// Ask the backend whether a key is configured; never request its actual value.
async function updateStatus(){try{const x=await(await fetch('/api/status')).json();$('status').textContent=x.geminiConfigured?'Gemini key configured':'Gemini key not configured';}catch{$('status').textContent='Server unavailable';}}
// Send the new API key to the localhost backend, which stores it in a private local file.
async function saveKey(){const key=$('apikey').value.trim();if(!key){showError('Paste your own Gemini key first.');return;}
 try{const r=await fetch('/api/config',{method:'POST',headers:{'Content-Type':'application/json'},body:JSON.stringify({apiKey:key})});const d=await r.json();if(!r.ok)throw Error(d.error);$('apikey').value='';$('keymessage').textContent='API key saved locally. It will not appear in the browser URL or API responses.';await updateStatus();}catch(e){showError(e.message);}}
// Validate fields, call GET or JSON POST /add, then render the returned word and numeric results.
async function calculate(){ $('error').hidden=true;let data;
 try{data={firstNumber:parseNumber($('first').value),secondNumber:parseNumber($('second').value),language:$('language').value,comment:$('comment').value};}catch(e){showError(e.message);return;}
 $('calculate').disabled=true;$('source').textContent='Calculating…';
 try{const method=$('method').value;const r=method==='GET'?await fetch('/add?'+new URLSearchParams(data)):await fetch('/add',{method:'POST',headers:{'Content-Type':'application/json'},body:JSON.stringify(data)});
 const body=await r.json();if(!r.ok)throw Error(body.error||'Request failed');latestWords=body.resultWords;$('words').textContent=latestWords;$('sum').textContent=String(body.sum);
 $('source').textContent=body.provider==='gemini'?'Gemini translation': 'Verified local English number words';$('speak').disabled=false;if(body.warning)showError(body.warning);
 }catch(e){showError(e.message);$('source').textContent='Error';}finally{$('calculate').disabled=false;}}
// Best-effort TTS fallback: relies on voices provided by the OS/browser, which may be absent.
function browserSpeak(){if(!window.speechSynthesis)throw Error('No browser speech synthesis available.');window.speechSynthesis.cancel();
 const u=new SpeechSynthesisUtterance(latestWords);u.lang=locales[$('language').value]||'en-US';u.rate=.9;u.onerror=e=>showError('Browser speech failed ('+e.error+'). Check your system audio output and installed voices.');window.speechSynthesis.speak(u);}
// Ask Gemini for speech audio; play the WAV in-browser or report failure and try fallback.
async function speak(){if(!latestWords)return;$('error').hidden=true;$('speak').disabled=true;
 try{const r=await fetch('/api/speak',{method:'POST',headers:{'Content-Type':'application/json'},body:JSON.stringify({text:latestWords,language:$('language').value})});
 const data=await r.json();if(!r.ok)throw Error(data.error||'Gemini TTS unavailable');if(!data.audio)throw Error('No audio data was returned');
 const audio=new Audio('data:audio/wav;base64,'+data.audio);audio.onerror=()=>showError('Audio playback failed. Check browser/site audio and speaker output.');await audio.play();$('source').textContent='Playing Gemini-generated speech';
 }catch(e){showError('Gemini speech unavailable ('+e.message+'). Trying the browser voice.');try{browserSpeak();}catch(x){showError(x.message);}}finally{$('speak').disabled=false;}}
// Record microphone input, encode base64, request Gemini transcription, then fill the selected input.
async function startMic(which){$('error').hidden=true;const dest=$(which+'-heard');dest.textContent='Requesting microphone permission…';
 if(!navigator.mediaDevices?.getUserMedia||!window.MediaRecorder){showError('This browser lacks microphone recording. Try Chromium on localhost.');return;}
 let stream,rec;
 try{stream=await navigator.mediaDevices.getUserMedia({audio:true});
 const supported=['audio/webm;codecs=opus','audio/webm','audio/ogg;codecs=opus'].find(t=>MediaRecorder.isTypeSupported(t));
 if(!supported)throw Error('No supported audio format. Try Chromium.');
 const chunks=[];rec=new MediaRecorder(stream,{mimeType:supported});rec.ondataavailable=e=>{if(e.data.size)chunks.push(e.data);};
 rec.onstop=async()=>{try{const blob=new Blob(chunks,{type:supported});if(blob.size>2000000)throw Error('Audio too long (2 MB max).');const b64=await new Promise((resolve,reject)=>{let rd=new FileReader();rd.onload=()=>resolve(String(rd.result).split(',')[1]);rd.onerror=reject;rd.readAsDataURL(blob);});
 dest.textContent='Gemini is transcribing…';const r=await fetch('/api/transcribe',{method:'POST',headers:{'Content-Type':'application/json'},body:JSON.stringify({audio:b64,mimeType:supported})});const data=await r.json();if(!r.ok)throw Error(data.error);$(which).value=data.number;dest.textContent='Heard: '+data.transcript+' → '+data.number;
 }catch(e){dest.textContent='Speech input failed';showError(e.message);}finally{stream.getTracks().forEach(t=>t.stop());}};
 rec.start();dest.textContent='Listening… speak one whole number (recording for 4 seconds).';setTimeout(()=>{if(rec.state==='recording')rec.stop();},4000);
 }catch(e){stream?.getTracks().forEach(t=>t.stop());dest.textContent='Microphone unavailable';showError(e.message);}}
$('savekey').addEventListener('click',saveKey);$('calculate').addEventListener('click',calculate);$('speak').addEventListener('click',speak);
document.querySelectorAll('.mic').forEach(b=>b.addEventListener('click',()=>startMic(b.dataset.input)));
['first','second'].forEach(id=>$(id).addEventListener('keydown',e=>{if(e.key==='Enter')calculate();}));updateStatus();
