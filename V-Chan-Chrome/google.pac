function FindProxyForURL(url,host) {
 if(url.indexOf("https:")===0 && /^(www\.|images\.)?google\.com$/.test(host))
   return "SOCKS5 127.0.0.1:19050";
 return "DIRECT";
}
