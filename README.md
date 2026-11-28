# ✈️ Flight Price Watcher

Monitor automatizado de passagens aéreas desenvolvido com **Java 21** e **Spring Boot**, integrado ao **Google Flights (via SerpApi)**, **Telegram Bot API** e **GitHub Actions** para execução agendada na nuvem sem custo de servidor.

## 🚀 Funcionalidades

- **Varredura por Intervalo de Datas (`BETWEEN`):** analisa janelas flexíveis entre uma data inicial e final, calculando automaticamente a data de volta conforme a duração desejada da viagem.
- **Gestão Inteligente de Cota (FinOps):** utiliza amostragem configurável (`passo-dias`) e limite rígido de requisições por execução (`max-consultas`) para operar dentro da camada gratuita da API.
- **Alertas Ricos no Telegram:** envia notificações em Markdown para um ou múltiplos destinatários (`chat-ids`), incluindo companhia aérea, quantidade de paradas, horários, datas formatadas em PT-BR e link direto para a busca no Google Flights.
- **Execução Serverless via CI/CD:** roda diariamente de forma agendada (`cron`) ou sob demanda (`workflow_dispatch`) utilizando **GitHub Actions** e **GitHub Secrets**.

## 🛠️ Stack Tecnológica

- **Linguagem:** Java 21
- **Framework:** Spring Boot 3.4 (Spring Web `RestClient`, `@ConfigurationProperties`, `CommandLineRunner`)
- **Build:** Maven
- **Integrações:** SerpApi (Google Flights Engine) & Telegram Bot API
- **Automação & Deploy:** GitHub Actions / Docker (Multi-stage build)

## ⚙️ Configuração (`application.yml`)

```yaml
monitor:
  notificar-sempre: false
  intervalos:
    - nome: "Janela BSB -> REC (Jan a Jul)"
      origem: BSB
      destino: REC
      data-inicio: 2027-01-10
      data-fim: 2027-07-25
      duracao-dias: 5
      passo-dias: 21
      max-consultas: 10
      preco-alvo-brl: 900.00