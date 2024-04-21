//解决浏览器直接输入html静态资源漏洞
try {
    var url = location.href;
    if(/.html$/i.test(url)||!/#/i.test(url)){
       localStorage.clear();
        window.location.href = '/index.html';
    }
} catch (error) {

}
