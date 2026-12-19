# Optional companion project page for Mise. It is not the Android app and is not
# required for the PICO Space Program submission.
#
# Render (or any Docker host) runs:
#   docker build -t mise-site .
#   docker run -p 8080:8080 -e PORT=8080 mise-site
# The static server binds the PORT environment variable on all interfaces.
FROM python:3.12-slim

WORKDIR /app
COPY site/ ./

ENV PORT=8080
EXPOSE 8080

CMD ["sh", "-c", "python3 -m http.server ${PORT:-8080} --bind 0.0.0.0"]
