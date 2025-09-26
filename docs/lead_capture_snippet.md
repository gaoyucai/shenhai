# 线索采集脚本使用说明

本脚本用于在公开站点采集 UTM、落地页、Referrer、GA Client ID 等字段，并合并到提交后端的表单数据中。

## 引入脚本

在公开站点的表单页面引入（确保在提交逻辑之前加载）：

```html
<script src="/docs/lead-capture.js"></script>
```

或直接复制 `docs/lead-capture.js` 内容到你的网站打包代码中。

## 获取采集信息

在提交 JSON 时，合并采集信息：

```js
const extra = window.leadTracker.collect();
await fetch('/api/contact/submit', {
  method: 'POST',
  headers: { 'Content-Type': 'application/json' },
  body: JSON.stringify({
    name, email, phone, subject, message, company,
    ...extra
  })
});
```

报价表单同理，提交至 `/api/quote/submit`。

## 采集字段

- utm_source, utm_medium, utm_campaign, utm_term, utm_content
- gclid, fbclid
- landing_page（当前完整 URL）
- referrer（document.referrer）
- ga_client_id（从 `_ga` Cookie 提取）
- ga_session_id（尽力从 `_ga_*` Cookie 推断，若不可得为空）

注意：脚本仅采集信息，不会自动发起请求或修改你的表单逻辑。

