<%@ page language="java" contentType="text/html; charset=UTF-8"
    pageEncoding="UTF-8"%>
<%@ page import="
	org.iottree.core.*,
	org.iottree.core.util.*,
	java.io.*,
	java.util.*,
	java.net.*,org.iottree.core.ecp.*,
	java.util.*"%><!DOCTYPE html>
<html>
<body>
<canvas id="cv" width="800" height="600" style="border:1px solid #ccc"></canvas>
<script>
const canvas = document.getElementById('cv');
const ctx = canvas.getContext('2d');

// ---------- 矩阵工具 ----------
// 矩阵 [a,b,c,d,e,f] 对应 | a c e |
//                        | b d f |
//                        | 0 0 1 |
function mul(m1, m2) {
  return [
    m1[0]*m2[0] + m1[2]*m2[1],
    m1[1]*m2[0] + m1[3]*m2[1],
    m1[0]*m2[2] + m1[2]*m2[3],
    m1[1]*m2[2] + m1[3]*m2[3],
    m1[0]*m2[4] + m1[2]*m2[5] + m1[4],
    m1[1]*m2[4] + m1[3]*m2[5] + m1[5],
  ];
}
const T = (x, y) => [1,0,0,1,x,y];
const R = (rad) => {
  const c = Math.cos(rad), s = Math.sin(rad);
  return [c,s,-s,c,0,0];
};
const applyMat = (m, x, y) => ({
  x: m[0]*x + m[2]*y + m[4],
  y: m[1]*x + m[3]*y + m[5],
});

// 当前全局矩阵（初始为单位矩阵）
let M = [1,0,0,1,0,0];
// 矩阵栈，配合 save/restore
const matStack = [];

// 封装：和 ctx 变换同步更新矩阵
function save()  { ctx.save();  matStack.push(M); }
function restore() { ctx.restore(); M = matStack.pop(); }
function translate(x, y) { ctx.translate(x, y); M = mul(M, T(x, y)); }
function rotate(rad)    { ctx.rotate(rad);    M = mul(M, R(rad)); }

// 把当前矩阵下的局部点转全局
function toGlobal(x, y) { return applyMat(M, x, y); }

// ---------- 绘制一个子图（矩形），返回它的全局四角 ----------
function drawSubShape(w, h, color) {
  // 子图内部的局部绘制：可能还有自己的 translate/rotate
  save();
  translate(w / 2, h / 2);      // 子图内部先平移到自身中心
  rotate(Math.PI / 8);          // 子图内部再旋转
  ctx.fillStyle = color;
  ctx.fillRect(-w / 2, -h / 2, w, h);

  // 关键：在此刻（restore 之前）把矩形四角映射到全局
  const corners = [
    toGlobal(-w / 2, -h / 2),
    toGlobal( w / 2, -h / 2),
    toGlobal( w / 2,  h / 2),
    toGlobal(-w / 2,  h / 2),
  ];
  restore();
  return corners;
}

// ---------- 主流程 ----------
ctx.clearRect(0, 0, canvas.width, canvas.height);

save();
translate(200, 150);            // 第一次 translate 到起点
rotate(Math.PI / 6);            // 整体旋转 30°
translate(50, 30);              // 第二次 translate 到子图基准点

// 在这个基准坐标系下绘制多个子图
const poly1 = drawSubShape(80, 50, 'rgba(255,0,0,0.6)');
translate(120, 0);              // 移动到下一个子图位置
const poly2 = drawSubShape(60, 60, 'rgba(0,128,255,0.6)');
translate(0, 100);
const poly3 = drawSubShape(70, 40, 'rgba(0,180,0,0.6)');

restore();

// 用全局 polygon 描边验证：和绘制内容完全吻合
ctx.strokeStyle = '#111111';
ctx.lineWidth = 3;
for (const poly of [poly1, poly2, poly3]) {
  ctx.beginPath();
  ctx.moveTo(poly[0].x, poly[0].y);
  for (let i = 1; i < poly.length; i++) ctx.lineTo(poly[i].x, poly[i].y);
  ctx.closePath();
  ctx.stroke();
}
</script>
</body>
</html>