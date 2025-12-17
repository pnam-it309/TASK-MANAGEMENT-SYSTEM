# Stage 1: Build the application
FROM node:20-alpine as builder

WORKDIR /app

# Copy package definition
COPY package*.json ./

# Install dependencies (use ci for consistent installs)
# If you run into native dependency issues, you might need to add: apk add --no-cache python3 make g++
RUN npm ci

# Copy source code
COPY . .

# Build for production
# VITE_API_BASE_URL can be set here or handled via runtime replacement in Nginx
RUN npm run build

# Stage 2: Serve with Nginx
FROM nginx:stable-alpine as production

# Install bash for the entrypoint script (optional, if complex logic needed)
RUN apk add --no-cache bash

# Copy build artifacts from Stage 1
COPY --from=builder /app/dist /usr/share/nginx/html

# Copy custom Nginx configuration
COPY nginx.conf /etc/nginx/conf.d/default.conf

# Expose port 80
EXPOSE 80

# Command to run Nginx
CMD ["nginx", "-g", "daemon off;"]
