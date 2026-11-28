<template>
  <div class="ls-dishes-console">
    <router-view />
  </div>
</template>

<style scoped>
/* Keep Halo's page-header and workspace geometry; only this plugin inherits the palette. */
.ls-dishes-console {
  display: contents;
  font-family: var(--ls-font-sans);
}

.ls-dishes-console :deep(.dishes-page),
.ls-dishes-console :deep(.orders-page),
.ls-dishes-console :deep(.settings-page) {
  min-width: 0;
  padding: 32px;
  color: var(--ls-dishes-ink);
}

.ls-dishes-console :deep(.dishes-main-card),
.ls-dishes-console :deep(.category-card),
.ls-dishes-console :deep(.orders-main-card),
.ls-dishes-console :deep(.settings-card) {
  border-radius: var(--ls-radius-control);
  border-color: var(--ls-dishes-line);
  background: var(--ls-dishes-surface);
  box-shadow: none;
}

@media (max-width: 760px) {
  .ls-dishes-console :deep(.dishes-page),
  .ls-dishes-console :deep(.orders-page),
  .ls-dishes-console :deep(.settings-page) {
    padding: 16px;
  }
}
</style>
