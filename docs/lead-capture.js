(function(w){
  function getQueryParams(){
    var p = {};
    var s = w.location.search || '';
    if (s.startsWith('?')) s = s.slice(1);
    s.split('&').forEach(function(kv){
      if(!kv) return; var i=kv.indexOf('=');
      var k = i>=0? decodeURIComponent(kv.slice(0,i)) : decodeURIComponent(kv);
      var v = i>=0? decodeURIComponent(kv.slice(i+1)) : '';
      p[k] = v;
    });
    return p;
  }
  function getCookie(name){
    var m = document.cookie.match(new RegExp('(?:^|; )'+name.replace(/([.$?*|{}()\[\]\\\/\+^])/g,'\\$1')+'=([^;]*)'));
    return m? decodeURIComponent(m[1]) : null;
  }
  function extractGaClientId(){
    var ga = getCookie('_ga');
    if(!ga) return null; // e.g. GA1.1.1234567890.1699999999
    var parts = ga.split('.');
    if(parts.length >= 4){
      return parts[2] + '.' + parts[3];
    }
    return ga;
  }
  function extractGaSessionId(){
    // Try to find a _ga_* cookie and use the last part as session id if possible
    var cookies = document.cookie.split(';').map(function(s){return s.trim();});
    for (var i=0;i<cookies.length;i++){
      var c = cookies[i];
      if (c.startsWith('_ga_')){
        var eq = c.indexOf('='); if (eq<0) continue;
        var val = decodeURIComponent(c.slice(eq+1));
        // format may vary; keep raw value as best effort
        return val;
      }
    }
    return null;
  }
  function collect(){
    var q = getQueryParams();
    return {
      utm_source: q.utm_source || null,
      utm_medium: q.utm_medium || null,
      utm_campaign: q.utm_campaign || null,
      utm_term: q.utm_term || null,
      utm_content: q.utm_content || null,
      gclid: q.gclid || null,
      fbclid: q.fbclid || null,
      landing_page: w.location.href,
      referrer: document.referrer || null,
      ga_client_id: extractGaClientId(),
      ga_session_id: extractGaSessionId()
    };
  }
  w.leadTracker = { collect: collect };
})(window);

