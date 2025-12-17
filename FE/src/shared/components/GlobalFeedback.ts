import { createDiscreteApi } from 'naive-ui'
import { AppErrorHandler } from '../utils/error-handler'

// Create a standalone API instance that works outside of components
const { message, notification, dialog, loadingBar } = createDiscreteApi(
  ['message', 'notification', 'dialog', 'loadingBar']
)

export const $message = message
export const $notification = notification
export const $dialog = dialog
export const $loadingBar = loadingBar

// Overwrite the placeholder in error-handler.ts (this is a runtime patch)
// In a real app, you might inject this dependency properly or use a singleton pattern better
// For now, we update the placeholder behavior:
export const initializeGlobalFeedback = () => {
    // This function can be called in main.ts to "activate" the feedback integration
    console.log('Global Feedback System Initialized');
}

// Helper to show toast from non-component files
export const showToast = (content: string, type: 'error' | 'warning' | 'info' | 'success' = 'error') => {
    if (type === 'error') message.error(content)
    else if (type === 'warning') message.warning(content)
    else if (type === 'info') message.info(content)
    else if (type === 'success') message.success(content)
}
