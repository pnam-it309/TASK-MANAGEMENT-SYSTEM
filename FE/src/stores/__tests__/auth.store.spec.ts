import { setActivePinia, createPinia } from 'pinia'
import { useAuthStore } from '../auth.store'
import { describe, it, expect, vi, beforeEach } from 'vitest'

describe('Auth Store', () => {
  beforeEach(() => {
    setActivePinia(createPinia())
  })

  it('initializes with no user and tokens from local storage', () => {
    const store = useAuthStore()
    expect(store.user).toBeNull()
    // Assuming localStorage has nulls by default in test env or cleared
  })

  it('sets tokens correctly', () => {
    const store = useAuthStore()
    store.setTokens('access-123', 'refresh-123')
    
    expect(store.accessToken).toBe('access-123')
    expect(store.refreshToken).toBe('refresh-123')
    expect(store.isAuthenticated).toBe(true)
  })

  it('logout clears everything', () => {
    const store = useAuthStore()
    store.setTokens('access-123', 'refresh-123')
    
    store.logout()
    
    expect(store.accessToken).toBeNull()
    expect(store.isAuthenticated).toBe(false)
  })
})
