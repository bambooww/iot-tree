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
<head>
  <meta charset="UTF-8">
  <title>translate-rotate-translate 绘制旋转矩形</title>
  <style>
    body { margin: 20px; font-family: sans-serif; }
    canvas { border: 1px solid #ccc; background: #fafafa; }
    .legend { margin-top: 10px; font-size: 14px; }
    .legend span { display: inline-block; margin-right: 16px; }
    .dot { display: inline-block; width: 10px; height: 10px; border-radius: 50%; vertical-align: middle; margin-right: 4px; }
  </style>
</head>
<body>
  <canvas id="cv" width="700" height="520"></canvas>
  <div class="legend">
    <span><i class="dot" style="background:#ff4d4f"></i>原始矩形（虚线）</span>
    <span><i class="dot" style="background:#1677ff"></i>旋转 90°</span>
    <span><i class="dot" style="background:#52c41a"></i>旋转 180°</span>
    <span><i class="dot" style="background:#fa8c16"></i>旋转 270°</span>
  </div>

<script>
const canvas = document.getElementById('cv');
const ctx = canvas.getContext('2d');

const X = 220, Y = 160, W = 160, H = 80;

/**
 * 严格用 translate → rotate → translate 绘制矩形。
 * 效果：绕矩形中心旋转 angleRad 后，其包围盒左上角与原始左上角 (x, y) 重合。
 * 矩形只绘制一次（fillRect），没有额外描边。
 */
function drawRectByTRT(ctx, x, y, w, h, angleRad, color) {
  const cx = x + w / 2;
  const cy = y + h / 2;

  const cosA = Math.cos(angleRad);
  const sinA = Math.sin(angleRad);

  // 旋转后包围盒宽高
  const bboxW = w * Math.abs(cosA) + h * Math.abs(sinA);
  const bboxH = w * Math.abs(sinA) + h * Math.abs(cosA);

  // 包围盒左上角（旋转后）
  const bboxLeft = cx - bboxW / 2;
  const bboxTop  = cy - bboxH / 2;

  // 需要的全局补偿位移
  const dx = x - bboxLeft;
  const dy = y - bboxTop;

  // 把全局位移转到旋转后的局部坐标系（因为第三次 translate 在旋转后坐标系里）
  const localDx =  dx * cosA + dy * sinA;
  const localDy = -dx * sinA + dy * cosA;

  ctx.save();
  ctx.translate(cx, cy);        // 1. 移到中心
  ctx.rotate(angleRad);         // 2. 绕中心旋转
  ctx.translate(localDx, localDy); // 3. 补偿，使包围盒左上角对准 (x,y)
  ctx.fillStyle = color;
  ctx.fillRect(-w / 2, -h / 2, w, h); // 4. 绘制（唯一一次绘制）
  ctx.restore();
}

// ---------- 页面 ----------
ctx.clearRect(0, 0, canvas.width, canvas.height);

// 原始矩形（虚线） + 左上角标记
ctx.save();
ctx.strokeStyle = '#ff4d4f';
ctx.lineWidth = 2;
ctx.setLineDash([6, 4]);
ctx.strokeRect(X, Y, W, H);
ctx.restore();
ctx.beginPath();
ctx.arc(X, Y, 4, 0, Math.PI * 2);
ctx.fillStyle = '#ff4d4f';
ctx.fill();

// 三个旋转矩形
drawRectByTRT(ctx, X, Y, W, H, Math.PI / 2,       'rgba(22,119,255,0.65)');
drawRectByTRT(ctx, X, Y, W, H, Math.PI,           'rgba(82,196,26,0.65)');
drawRectByTRT(ctx, X, Y, W, H, Math.PI * 1.5,     'rgba(250,140,22,0.65)');

// 每个旋转后包围盒左上角都落在 (X, Y)，画个黑点验证
ctx.beginPath();
ctx.arc(X, Y, 4, 0, Math.PI * 2);
ctx.fillStyle = '#000';
ctx.fill();

// 说明
ctx.fillStyle = '#333';
ctx.font = '14px sans-serif';
ctx.fillText('三次变换 translate → rotate → translate 后，fillRect 只画一次', X - 60, Y - 40);
</script>
</body>
