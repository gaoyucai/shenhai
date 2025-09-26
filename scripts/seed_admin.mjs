import fs from "fs";
const BASE = process.env.BASE || "http://localhost:8085";
const USER = process.env.ADMIN_USER || "admin";
const PASS = process.env.ADMIN_PASS || "admin123";

async function http(path, options={}){
  const res = await fetch(BASE+path, { headers: { "Content-Type":"application/json", ...(options.headers||{}) }, ...options });
  const text = await res.text();
  let data; try{ data = JSON.parse(text) } catch{ data = { raw:text } }
  if (!res.ok) throw new Error(`HTTP ${res.status}: ${text}`);
  return data;
}

async function login(){
  const data = await http("/api/admin/login", { method:"POST", body: JSON.stringify({ username: USER, password: PASS }) });
  if (!data?.data?.token) throw new Error("login failed");
  return data.data.token;
}

async function authed(path, token, options={}){
  const headers = { ...(options.headers||{}), Authorization: `Bearer ${token}` };
  return http(path, { ...options, headers });
}

async function findBySlug(listPath, slug, token){
  const data = await authed(`${listPath}?page=1&size=50&q=${encodeURIComponent(slug)}`, token);
  const hit = data?.data?.content?.find?.(x => x.slug === slug);
  return hit?.id || null;
}

async function ensureCategory(token, payload){
  const id = await findBySlug("/api/admin/categories", payload.slug, token);
  if (id) return id;
  const created = await authed("/api/admin/categories", token, { method:"POST", body: JSON.stringify(payload) });
  return created?.data?.id;
}

async function ensureProduct(token, payload){
  const id = await findBySlug("/api/admin/products", payload.slug, token);
  if (id) return id;
  const created = await authed("/api/admin/products", token, { method:"POST", body: JSON.stringify(payload) });
  return created?.data?.id;
}

async function ensureSolution(token, payload){
  const id = await findBySlug("/api/admin/solutions", payload.slug, token);
  if (id) return id;
  const created = await authed("/api/admin/solutions", token, { method:"POST", body: JSON.stringify(payload) });
  return created?.data?.id;
}

(async () => {
  try{
    const token = await login();
    const catId = await ensureCategory(token, {
      name: "Position Sensors",
      slug: "position-sensors",
      description: "Position detection sensors for robotics and industrial automation",
      image_url: "/images/categories/position.jpg",
      is_active: true, is_deleted: false, sort_order: 3
    });
    console.log("category:", catId);

    const prodId = await ensureProduct(token, {
      name: "PS-100 Position Sensor",
      slug: "ps-100",
      category_id: catId,
      description: "High-precision position sensing for robotic joints and linear guides",
      image_url: "/images/products/ps-100.jpg",
      features: ["High resolution","Low noise","Wide temperature range"],
      applications: ["Robotic arm joints","Linear guide monitoring"],
      specifications: { Resolution: "0.1°", Output: "Analog/PWM", "Supply Voltage": "5V" },
      is_featured: true, is_active: true, is_deleted: false
    });
    console.log("product:", prodId);

    const solId = await ensureSolution(token, {
      name: "Robot Arm Positioning",
      slug: "robot-arm-positioning",
      title: "机器人关节位置检测方案",
      subtitle: "协作机器人/关节角度检测",
      description: "基于高分辨率传感器的关节角度精准检测方案",
      image_url: "/images/solutions/robot-arm.jpg",
      features: ["High accuracy","Low latency"],
      applications: ["Collaborative robots","Industrial robots"],
      is_active: true, is_deleted: false
    });
    console.log("solution:", solId);

    console.log("OK");
  } catch(e){
    console.error("seed failed:", e?.message || e);
    process.exit(1);
  }
})();
