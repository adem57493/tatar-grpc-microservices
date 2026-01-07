# Frontend Dockerfile
FROM node:20-alpine as builder

WORKDIR /app

# Package files kopyala
COPY package*.json ./

# Bağımlılıkları yükle
RUN npm install

# Kaynak kodları kopyala
COPY . .

# Build
RUN npm run build

# Production stage
FROM nginx:alpine

# Nginx config
COPY nginx.conf /etc/nginx/nginx.conf

# Build dosyalarını kopyala
COPY --from=builder /app/dist /usr/share/nginx/html

# Port expose
EXPOSE 3000

CMD ["nginx", "-g", "daemon off;"]







