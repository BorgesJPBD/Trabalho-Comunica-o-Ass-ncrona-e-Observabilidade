#!/usr/bin/env bash
# Demonstração: o consumidor é interrompido e as mensagens ficam guardadas na fila.
# Rode a partir da pasta raiz do projeto:  bash scripts/demo-interrupcao.sh
set -e

fila() {
  echo "--- Situação da fila (pendentes / em processamento) ---"
  docker compose exec -T rabbitmq rabbitmqctl -q list_queues name messages_ready messages_unacknowledged
  echo
}

echo "== 1) Enviando 10 tarefas com o consumidor LIGADO =="
curl -s -X POST "http://localhost:8080/tarefas?quantidade=10"; echo
sleep 3; fila

echo "== Aguardando o consumidor terminar (cerca de 25 s) =="
sleep 25; fila

echo "== 2) PARANDO o consumidor =="
docker compose stop consumidor
echo

echo "== 3) Enviando mais 15 tarefas com o consumidor DESLIGADO =="
curl -s -X POST "http://localhost:8080/tarefas?quantidade=15"; echo
sleep 2; fila
echo ">> As 15 mensagens ficaram guardadas na fila. Veja o dashboard: pendentes > 10 e alerta disparando."
echo ">> Aguardando 45 s para o alerta aparecer no Grafana/Prometheus..."
sleep 45

echo "== 4) INICIANDO o consumidor novamente =="
docker compose start consumidor
echo ">> Acompanhe os logs: docker compose logs -f consumidor"
sleep 20; fila

echo "== Resumo do produtor =="
curl -s "http://localhost:8080/tarefas/resumo"; echo
