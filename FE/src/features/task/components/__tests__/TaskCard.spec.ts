import { mount } from '@vue/test-utils'
import TaskCard from '../TaskCard.vue'
import { describe, it, expect, vi } from 'vitest'
import { createPinia, setActivePinia } from 'pinia'

// Mock directives locally if needed, or rely on shallowMount to ignore them, 
// OR register global directives in test-setup. But local is safer for unit tests.
const vPermission = {
  mounted: (el: any, binding: any) => {
     // Mock behavior: do nothing or remove element if needed.
     // For this test, let's assume valid permission or simulate removal manually if we tested that.
  }
}

const vCleanHtml = {
    mounted: (el: any, binding: any) => {
        el.innerHTML = binding.value
    }
}

describe('TaskCard.vue', () => {
    beforeEach(() => {
        setActivePinia(createPinia())
    })

  it('renders task title and status correctly', () => {
    const task = {
      id: '1',
      title: 'Test Task',
      status: 'TODO',
      description: 'Run tests'
    } as any

    const wrapper = mount(TaskCard, {
      props: { task },
      global: {
          directives: {
              permission: vPermission,
              cleanHtml: vCleanHtml
          },
          stubs: {
              // Stub Naive UI components to be shallow or implement basic rendering
              NCard: { template: '<div><slot name="header-extra"></slot><slot></slot><slot name="footer"></slot></div>' },
              NTag: { template: '<span><slot /></span>' },
              NSpace: { template: '<div><slot /></div>' },
              NButton: { template: '<button @click="$emit(\'click\')"><slot /></button>' }
          }
      }
    })

    expect(wrapper.text()).toContain('Test Task')
    expect(wrapper.text()).toContain('Run tests')
    expect(wrapper.text()).toContain('TODO')
  })

  it('emits view event when View Details clicked', async () => {
    const task = {
        id: '123',
        title: 'Task B',
        status: 'DONE'
      } as any
  
      const wrapper = mount(TaskCard, {
        props: { task },
        global: {
            directives: {
                permission: vPermission,
                cleanHtml: vCleanHtml
            },
            stubs: {
                NCard: { template: '<div><slot /><slot name="footer"></slot></div>' },
                NTag: { template: '<span><slot /></span>' },
                NSpace: { template: '<div><slot /></div>' },
                NButton: { template: '<button @click="$emit(\'click\')"><slot /></button>' }
            }
        }
      })

      // Assuming "View Details" is the second button based on template order, 
      // OR we search by text if we render full component. 
      // With stubs, find all 'button'
      const buttons = wrapper.findAll('button')
      // 0: Delete, 1: View
      await buttons[1].trigger('click')

      expect(wrapper.emitted('view')).toBeTruthy()
      expect(wrapper.emitted('view')![0]).toEqual(['123'])
  })
})
