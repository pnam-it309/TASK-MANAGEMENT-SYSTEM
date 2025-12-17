import { toTypedSchema } from '@vee-validate/zod';
import * as z from 'zod';

/**
 * Reusable validation schemas & utilities built with Zod and Vee-Validate.
 * Ensure you have installed: npm install zod vee-validate @vee-validate/zod
 */

export const validators = {
  required: (message = 'This field is required') => z.string().min(1, { message }),
  email: (message = 'Invalid email address') => z.string().email({ message }),
  password: (min = 6) => z.string().min(min, { message: `Password must be at least ${min} characters` }),
  username: (min = 3) => z.string().min(min, { message: `Username must be at least ${min} characters` }),
};

export const createSchema = (schemaObject: z.ZodRawShape) => {
    return toTypedSchema(z.object(schemaObject));
};

export { z };
