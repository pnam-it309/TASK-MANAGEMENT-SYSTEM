import { useAuthStore } from '@/stores/auth.store';

type EventHandler = (data: any) => void;

interface WSMesssage {
  type: string;
  payload: any;
}

export class WebSocketService {
  private socket: WebSocket | null = null;
  private url: string;
  private reconnectInterval: number = 5000;
  private listeners: Map<string, EventHandler[]> = new Map();
  private shouldReconnect: boolean = true;

  constructor(url: string) {
    this.url = url;
  }

  connect() {
    this.shouldReconnect = true;
    const authStore = useAuthStore();
    // Assuming API Gateway accepts token in query param for WS upgrade
    const wsUrl = `${this.url}?access_token=${authStore.accessToken}`;
    
    console.log('Connecting to WebSocket:', this.url);
    this.socket = new WebSocket(wsUrl);

    this.socket.onopen = () => {
      console.log('WebSocket Connected');
      this.emit('connected', {});
    };

    this.socket.onmessage = (event) => {
      try {
        const message: WSMesssage = JSON.parse(event.data);
        const { type, payload } = message;
        this.emit(type, payload);
      } catch (e) {
        console.error('Error parsing WebSocket message', e);
      }
    };

    this.socket.onclose = () => {
      console.log('WebSocket Disconnected');
      if (this.shouldReconnect) {
        console.log(`Reconnecting in ${this.reconnectInterval / 1000}s...`);
        setTimeout(() => this.connect(), this.reconnectInterval);
      }
    };

    this.socket.onerror = (error) => {
      console.error('WebSocket Error', error);
      this.socket?.close();
    };
  }

  disconnect() {
    this.shouldReconnect = false;
    this.socket?.close();
  }

  on(event: string, handler: EventHandler) {
    if (!this.listeners.has(event)) {
      this.listeners.set(event, []);
    }
    this.listeners.get(event)?.push(handler);
  }

  off(event: string, handler: EventHandler) {
    const handlers = this.listeners.get(event);
    if (handlers) {
      const index = handlers.indexOf(handler);
      if (index > -1) {
        handlers.splice(index, 1);
      }
    }
  }

  emit(event: string, data: any) {
    const handlers = this.listeners.get(event);
    if (handlers) {
      handlers.forEach(h => h(data));
    }
  }
}

// Singleton instance
const WS_URL = import.meta.env.VITE_WS_URL || 'ws://localhost:8080/ws';
export const socketService = new WebSocketService(WS_URL);
