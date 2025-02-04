#!/bin/bash

# Start Ollama in the background.
/bin/ollama serve &
# Record Process ID.
pid=$!

# Pause for Ollama to start.
sleep 300

echo "🔴 Retrieving models..."
ollama pull llama3
ollama pull llava
ollama pull mistral
echo "🟢 Done!"

# Wait for Ollama process to finish.
wait $pid
