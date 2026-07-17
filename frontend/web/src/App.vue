<template>
  <router-view />
</template>

<style>
/* ============ CSS Variables ============ */
:root {
  --primary: #4A90D9;
  --primary-dark: #357ABD;
  --primary-light: #EBF2FD;
  --primary-bg: #F5F8FD;
  --white: #FFFFFF;
  --card: #FFFFFF;
  --border: #DCE7F5;
  --text: #1A2233;
  --text-secondary: #5A6A80;
  --text-muted: #8F9CAA;
  --price: #E84B3C;
  --warning: #F0A030;
  --danger: #E84B3C;
  --shadow-sm: 0 2px 10px rgba(74,144,217,.06);
  --shadow-md: 0 6px 20px rgba(74,144,217,.09);
  --radius-sm: 10px;
  --radius-md: 14px;
  --radius-lg: 20px;
  --transition: 0.25s cubic-bezier(0.4, 0, 0.2, 1);
}

* { margin: 0; padding: 0; box-sizing: border-box; }

body {
  font-family: -apple-system, BlinkMacSystemFont, 'Segoe UI', 'PingFang SC',
    'Hiragino Sans GB', 'Microsoft YaHei', sans-serif;
  background: var(--primary-bg);
  color: var(--text);
  -webkit-font-smoothing: antialiased;
}

/* Vant CSS 变量覆盖 */
:root {
  --van-blue: #4A90D9;
  --van-nav-bar-background: var(--white);
  --van-nav-bar-title-text-color: var(--text);
  --van-nav-bar-icon-color: #4A90D9;
  --van-nav-bar-text-color: #4A90D9;
  --van-cell-background: var(--white);
  --van-cell-text-color: var(--text);
  --van-cell-label-color: #5A6A80;
  --van-button-primary-background: #4A90D9;
  --van-button-primary-border-color: #4A90D9;
  --van-button-border-radius: 8px;
  --van-tag-border-radius: 20px;
  --van-cell-group-inset-border-radius: 14px;
}
</style>
