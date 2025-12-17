export interface Logger {
    log(message: string, ...args: any[]): void;
    warn(message: string, ...args: any[]): void;
    error(message: string | Error, ...args: any[]): void;
    info(message: string, ...args: any[]): void;
}

class ConsoleLogger implements Logger {
    log(message: string, ...args: any[]) {
        console.log(`%c[LOG]: ${message}`, 'color: green', ...args);
    }
    warn(message: string, ...args: any[]) {
        console.warn(`[WARN]: ${message}`, ...args);
    }
    error(message: string | Error, ...args: any[]) {
        console.error(`[ERROR]:`, message, ...args);
    }
    info(message: string, ...args: any[]) {
        console.info(`[INFO]: ${message}`, ...args);
    }
}

class SentryLogger implements Logger {
    log(message: string, ...args: any[]) {
         // Sentry.captureMessage(...)
         console.log(message, ...args);
    }
    warn(message: string, ...args: any[]) {
         // Sentry.captureMessage(message, 'warning')
         console.warn(message, ...args);
    }
    error(message: string | Error, ...args: any[]) {
         // Sentry.captureException(message)
         console.error(message, ...args);
    }
    info(message: string, ...args: any[]) {
         // Sentry.addBreadcrumb(...)
         console.info(message, ...args);
    }
}

// Factory
export const logger: Logger = import.meta.env.PROD 
    ? new SentryLogger() 
    : new ConsoleLogger();
