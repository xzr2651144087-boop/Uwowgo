<template>
  <div class="brand-logo" :class="[`brand-logo--${size}`, { 'brand-logo--stacked': stacked }]">
    <svg class="brand-logo__icon" viewBox="0 0 180 146" aria-hidden="true">
      <path class="brand-logo__handle" d="M61 46C61 24 74 10 90 10C106 10 119 24 119 46" />
      <path class="brand-logo__bag" d="M48 47H132C145 47 155 57 155 70L149 118C148 130 138 140 125 140H55C42 140 32 130 31 118L25 70C25 57 35 47 48 47Z" />
      <circle class="brand-logo__hole" cx="61" cy="72" r="5" />
      <circle class="brand-logo__hole" cx="119" cy="72" r="5" />
      <path class="brand-logo__wave" d="M128 27C136 16 151 11 166 15C160 28 145 34 128 27Z" />
      <path class="brand-logo__wave" d="M130 43C142 33 158 31 171 35C163 45 147 49 130 43Z" />
    </svg>

    <div class="brand-logo__text">
      <strong>Uwowgo优选商城</strong>
      <span v-if="subtitle">{{ subtitle }}</span>
    </div>
  </div>
</template>

<script setup lang="ts">
withDefaults(
  defineProps<{
    size?: 'sm' | 'md' | 'lg'
    stacked?: boolean
    subtitle?: string
  }>(),
  {
    size: 'md',
    stacked: false,
    subtitle: '',
  },
)
</script>

<style scoped>
.brand-logo {
  display: inline-flex;
  align-items: center;
  gap: 12px;
  color: var(--brand);
}

.brand-logo--stacked {
  flex-direction: column;
  align-items: flex-start;
}

.brand-logo__icon {
  flex-shrink: 0;
  width: 68px;
  height: auto;
  filter: drop-shadow(0 8px 14px rgba(190, 75, 52, 0.12));
}

.brand-logo__handle,
.brand-logo__wave {
  fill: none;
  stroke: currentColor;
  stroke-width: 9;
  stroke-linecap: round;
  stroke-linejoin: round;
}

.brand-logo__bag {
  fill: currentColor;
}

.brand-logo__hole {
  fill: #fff8f4;
}

.brand-logo__text strong {
  display: block;
  color: var(--brand);
  font-weight: 800;
  line-height: 1.05;
  letter-spacing: -0.03em;
}

.brand-logo__text span {
  display: block;
  margin-top: 4px;
  color: var(--muted);
  line-height: 1.4;
}

.brand-logo--sm .brand-logo__icon {
  width: 48px;
}

.brand-logo--sm .brand-logo__text strong {
  font-size: 1.02rem;
}

.brand-logo--sm .brand-logo__text span {
  font-size: 0.82rem;
}

.brand-logo--md .brand-logo__icon {
  width: 60px;
}

.brand-logo--md .brand-logo__text strong {
  font-size: 1.18rem;
}

.brand-logo--md .brand-logo__text span {
  font-size: 0.88rem;
}

.brand-logo--lg .brand-logo__icon {
  width: 96px;
}

.brand-logo--lg .brand-logo__text strong {
  font-size: 1.7rem;
}

.brand-logo--lg .brand-logo__text span {
  font-size: 0.98rem;
}
</style>
