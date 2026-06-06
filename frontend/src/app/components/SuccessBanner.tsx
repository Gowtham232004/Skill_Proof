'use client'

import BaseBanner from '@/app/components/BaseBanner'

interface SuccessBannerProps {
  message: string
  code?: string
  compact?: boolean
  actionLabel?: string
  onAction?: () => void
}

export default function SuccessBanner({
  message,
  code,
  compact = false,
  actionLabel,
  onAction,
}: SuccessBannerProps) {
  return (
    <BaseBanner
      message={message}
      code={code}
      compact={compact}
      actionLabel={actionLabel}
      onAction={onAction}
      borderColor="rgba(52,211,153,0.4)"
      backgroundColor="rgba(52,211,153,0.1)"
      textColor="#34D399"
      actionBorderColor="rgba(52,211,153,0.45)"
    />
  )
}
