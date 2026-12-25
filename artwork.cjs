const fs=require("fs"),path=require("path");
const {Resvg}=require(path.join(process.env.LOCALAPPDATA,"HinglishReply/tools/node_modules/@resvg/resvg-js"));
const data=fs.readFileSync('app/res/drawable/mark.xml','utf8');
const paths=Array.from(data.matchAll(/fillColor="(.*?)".*?pathData="(.*?)"/g),m=>'<path fill="'+m[1]+'" fill-rule="evenodd" d="'+m[2]+'"/>').join("");
const defs='<defs><linearGradient id="blue" x2="1" y2="1"><stop stop-color="#087dff"/><stop offset="1" stop-color="#4930df"/></linearGradient><linearGradient id="bg" x1="0" x2="1" y1=".3" y2=".7"><stop stop-color="#101246"/><stop offset="1" stop-color="#1229a2"/></linearGradient></defs>';
function render(file,w,h,body){
 const svg='<svg xmlns="http://www.w3.org/2000/svg" width="'+w+'" height="'+h+'" viewBox="0 0 '+w+' '+h+'">'+defs+body+'</svg>';
 fs.writeFileSync('store/'+file+'.svg',svg);fs.writeFileSync('store/'+file+'.png',new Resvg(svg,{font:{loadSystemFonts:true,defaultFontFamily:"Segoe UI"}}).render().asPng());
}
render("icon-512",512,512,'<rect width="512" height="512" fill="url(#blue)"/><g transform="translate(-76 -59) scale(5.75)">'+paths+'</g>');
render("feature-1024x500",1024,500,'<rect width="1024" height="500" fill="url(#bg)"/>'+
 [155,198,241,284,327].map(r=>'<circle cx="776" cy="245" r="'+r+'" fill="none" stroke="#9ec8ff" stroke-opacity=".18" stroke-width="2"/>').join("")+
 '<g transform="translate(647 120) rotate(-8 126 126)"><rect width="252" height="252" rx="64" fill="url(#blue)"/><g transform="translate(-30 -18) scale(2.75)">'+paths+'</g></g>'+
 '<g font-family="Segoe UI"><text x="94" y="223" fill="white" font-weight="700" letter-spacing="-5" font-size="116">Bolvi</text><text x="100" y="295" fill="#d4e9ff" font-size="36">AI replies in your style.</text><text x="102" y="359" fill="#8cfbdf" font-size="21" font-weight="600" letter-spacing="2">HINDI   /   ENGLISH   /   HINGLISH</text></g>');
