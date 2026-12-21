# Math Terror 1.1.0 — Forge 1.20.1

## O que mudou na 1.1.0
**Wendigo muito mais assustador**
- Modelo novo: corpo curvado, pescoço comprido, caveira de cervo com mandíbula que abre, chifres enormes
  e ramificados, costelas à mostra, braços longuíssimos e mãos com dedos de garra que mexem.
- Sons próprios: gemidos, grito de dor, grito de morte, rosnado de ataque, passos pesados e um rugido ao aparecer.
- Aparece, ruge e fica te encarando ~2,5 s antes de correr atrás de você.
- Batimento cardíaco que acelera conforme ele chega perto.
- Cinzas e flocos de neve caindo do corpo. Olhos brilhando.
- Persegue mais rápido de longe e um pouco mais devagar colado em você (dá pra despistar com habilidade).

**Mod bem mais completo**
- Sequência de acertos: cada 5 acertos seguidos = JACKPOT (3 prêmios). Quanto maior a sequência, mais difícil as perguntas.
- Tela da pergunta mostra o nível (Fácil / Médio / Difícil / Insano), sequência, bipes e a tela pisca nos últimos 3 s.
- Mais tipos de pergunta (sequências, resto da divisão, metade...) e mais recompensas (capacete, tridente...).
- Matou o Wendigo? Ele dropa o **Chifre de Wendigo** (troféu) e você ganha uma **recompensa épica**.
- Ovo de criação do Wendigo (aba "Ovos de criação" do criativo).
- **Arquivo de configuração**: `config/mathterror-common.toml` (tempo, intervalos, vida/dano/velocidade do Wendigo,
  liga/desliga batimento, etc). Dá pra mudar sem recompilar!

## Como atualizar (use o MESMO repositório)
1. Extraia este .zip numa pasta.
2. No GitHub, abra seu repositório → **Add file → Upload files**.
3. Selecione TUDO que está dentro da pasta extraída (Ctrl+A) e arraste. Arquivos com o mesmo nome serão substituídos.
4. **Commit changes**. A aba **Actions** compila sozinha (3 a 6 min).
5. Baixe o artifact **MathTerror-jar** → extraia → `mathterror-1.1.0.jar`.
6. No CurseForge, abra a pasta `mods` da instância, **APAGUE o `mathterror-1.0.0.jar` antigo** e coloque o novo.
   (Dois jars do mesmo mod fazem o jogo travar ao abrir.)

## Comandos de teste (com cheats)
- `/mathterror pergunta`  — faz uma pergunta agora
- `/mathterror wendigo`   — invoca o Wendigo
- `/mathterror limpar`    — remove todos os Wendigos

## Trocar os sons
Os sons foram gerados por computador. Para usar os seus, substitua os arquivos `.ogg` em
`src/main/resources/assets/mathterror/sounds/wendigo/` mantendo o mesmo nome (formato OGG, mono).
