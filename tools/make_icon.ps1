# 生成模组图标：深色圆角底 + 三层菜单列表（中间项高亮）+ 右上角按键帽。
# 仅用 System.Drawing，输出到 src/main/resources/assets/keybindconflictmenu/icon.png。
$ErrorActionPreference = 'Stop'
Add-Type -AssemblyName System.Drawing

$root = Split-Path -Parent $PSScriptRoot
$out = Join-Path $root 'src\main\resources\assets\keybindconflictmenu\icon.png'
New-Item -ItemType Directory -Force -Path (Split-Path -Parent $out) | Out-Null

$bmp = New-Object System.Drawing.Bitmap 128, 128
$g = [System.Drawing.Graphics]::FromImage($bmp)
$g.SmoothingMode = [System.Drawing.Drawing2D.SmoothingMode]::AntiAlias

# 圆角深色背景
$bgPath = New-Object System.Drawing.Drawing2D.GraphicsPath
$r = 22; $w = 128; $h = 128
$bgPath.AddArc(0, 0, $r, $r, 180, 90)
$bgPath.AddArc($w - $r, 0, $r, $r, 270, 90)
$bgPath.AddArc($w - $r, $h - $r, $r, $r, 0, 90)
$bgPath.AddArc(0, $h - $r, $r, $r, 90, 90)
$bgPath.CloseFigure()
$bgBrush = New-Object System.Drawing.SolidBrush ([System.Drawing.Color]::FromArgb(255, 24, 30, 44))
$g.FillPath($bgBrush, $bgPath)

# 三层菜单行
$rows = @(
    @{ y = 44; color = [System.Drawing.Color]::FromArgb(255, 214, 220, 230) },
    @{ y = 62; color = [System.Drawing.Color]::FromArgb(255, 244, 178, 52) },
    @{ y = 80; color = [System.Drawing.Color]::FromArgb(255, 214, 220, 230) }
)
foreach ($row in $rows) {
    $brush = New-Object System.Drawing.SolidBrush $row.color
    $g.FillRectangle($brush, 22, $row.y, 66, 9)
    $brush.Dispose()
}

# 按键帽
$keyBrush = New-Object System.Drawing.SolidBrush ([System.Drawing.Color]::FromArgb(255, 78, 140, 220))
$g.FillRectangle($keyBrush, 78, 18, 30, 22)
$keyBrush.Dispose()
$white = New-Object System.Drawing.SolidBrush ([System.Drawing.Color]::FromArgb(255, 255, 255, 255))
$g.FillRectangle($white, 84, 24, 18, 4)
$g.FillRectangle($white, 84, 32, 10, 3)
$white.Dispose()

$g.Dispose()
$bmp.Save($out, [System.Drawing.Imaging.ImageFormat]::Png)
$bmp.Dispose()
Write-Output "icon written: $out"
