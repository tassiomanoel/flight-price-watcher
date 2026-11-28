package br.com.tassio.flightpricewatcher.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Component
@ConfigurationProperties(prefix = "monitor")
public class MonitorProperties {

    private boolean notificarSempre = false;
    private List<IntervaloConfig> intervalos = new ArrayList<>();

    public boolean isNotificarSempre() {
        return notificarSempre;
    }

    public void setNotificarSempre(boolean notificarSempre) {
        this.notificarSempre = notificarSempre;
    }

    public List<IntervaloConfig> getIntervalos() {
        return intervalos;
    }

    public void setIntervalos(List<IntervaloConfig> intervalos) {
        this.intervalos = intervalos;
    }

    public static class IntervaloConfig {
        private String nome;
        private String origem;
        private String destino;
        private String dataInicio;
        private String dataFim;
        private int duracaoDias = 5;
        private int passoDias = 14;
        private int maxConsultas = 15;
        private BigDecimal precoAlvoBrl;

        public String getNome() { return nome; }
        public void setNome(String nome) { this.nome = nome; }

        public String getOrigem() { return origem; }
        public void setOrigem(String origem) { this.origem = origem; }

        public String getDestino() { return destino; }
        public void setDestino(String destino) { this.destino = destino; }

        public String getDataInicio() { return dataInicio; }
        public void setDataInicio(String dataInicio) { this.dataInicio = dataInicio; }

        public String getDataFim() { return dataFim; }
        public void setDataFim(String dataFim) { this.dataFim = dataFim; }

        public int getDuracaoDias() { return duracaoDias; }
        public void setDuracaoDias(int duracaoDias) { this.duracaoDias = duracaoDias; }

        public int getPassoDias() { return passoDias; }
        public void setPassoDias(int passoDias) { this.passoDias = passoDias; }

        public int getMaxConsultas() { return maxConsultas; }
        public void setMaxConsultas(int maxConsultas) { this.maxConsultas = maxConsultas; }

        public BigDecimal getPrecoAlvoBrl() { return precoAlvoBrl; }
        public void setPrecoAlvoBrl(BigDecimal precoAlvoBrl) { this.precoAlvoBrl = precoAlvoBrl; }
    }
}