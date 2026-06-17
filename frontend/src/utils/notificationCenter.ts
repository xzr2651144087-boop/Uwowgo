export const NOTIFICATION_REFRESH_EVENT = 'uwowgo-notification-refresh'

export function emitNotificationRefresh() {
  window.dispatchEvent(new Event(NOTIFICATION_REFRESH_EVENT))
}
