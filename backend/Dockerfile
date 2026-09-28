# Imagen oficial de PHP con Apache integrado
FROM php:8.3-apache

# La imagen no trae el driver de MySQL para PDO: lo compilamos e instalamos
RUN docker-php-ext-install pdo_mysql

# Apache sirve solo backend/public/; config/ y helpers/ quedan fuera de la web
ENV APACHE_DOCUMENT_ROOT=/var/www/html/public
RUN sed -ri 's!/var/www/html!${APACHE_DOCUMENT_ROOT}!g' \
        /etc/apache2/sites-available/*.conf \
        /etc/apache2/apache2.conf
