<script setup lang="ts">
import { getPublicBrandSubtitle, getPublicBrandTitle } from '@/utils/publicBranding'
import { resolveMediaUrl } from '@/utils/mediaUrl'

const customLogo = (window as unknown as { __DISHES_PUBLIC_LOGO__?: string }).__DISHES_PUBLIC_LOGO__
const logo = resolveMediaUrl(customLogo) || `${import.meta.env.BASE_URL}chef-hat.svg`
</script>

<template>
  <header class="ls-brand">
    <img :src="logo" alt="" class="ls-brand__logo" width="48" height="48" />
    <div>
      <p class="ls-brand__kicker">LEMONSLICE CLOUD</p>
      <h1>{{ getPublicBrandTitle() }}</h1>
      <p class="ls-brand__subtitle">{{ getPublicBrandSubtitle() }}</p>
    </div>
  </header>
</template>
