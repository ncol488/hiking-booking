FROM node:22-alpine AS build
WORKDIR /app
COPY frontend/package*.json ./
RUN npm ci
COPY frontend/ ./
RUN npm run build

FROM nginx:1.29-alpine
COPY docker/frontend/nginx.conf /etc/nginx/conf.d/default.conf
COPY --from=build /app/dist/ /tmp/dist/
RUN cp -r /tmp/dist/*/browser/. /usr/share/nginx/html/ && rm -rf /tmp/dist
EXPOSE 80
