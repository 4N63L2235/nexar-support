
package com.nexar.nexar.estadisticas.dto;

import java.util.Map;

public class EstadisticasResponse {

    private long totalTickets;
    private long abiertos;
    private long asignados;
    private long enProceso;
    private long resueltos;
    private long cerrados;

    private Map<String, Long> ticketsPorPrioridad;
    private Map<String, Long> ticketsPorTecnico;

    private double porcentajeResolucion;

    public long getTotalTickets() {
        return totalTickets;
    }

    public void setTotalTickets(long totalTickets) {
        this.totalTickets = totalTickets;
    }

    public long getAbiertos() {
        return abiertos;
    }

    public void setAbiertos(long abiertos) {
        this.abiertos = abiertos;
    }

    public long getAsignados() {
        return asignados;
    }

    public void setAsignados(long asignados) {
        this.asignados = asignados;
    }

    public long getEnProceso() {
        return enProceso;
    }

    public void setEnProceso(long enProceso) {
        this.enProceso = enProceso;
    }

    public long getResueltos() {
        return resueltos;
    }

    public void setResueltos(long resueltos) {
        this.resueltos = resueltos;
    }

    public long getCerrados() {
        return cerrados;
    }

    public void setCerrados(long cerrados) {
        this.cerrados = cerrados;
    }

    public Map<String, Long> getTicketsPorPrioridad() {
        return ticketsPorPrioridad;
    }

    public void setTicketsPorPrioridad(Map<String, Long> ticketsPorPrioridad) {
        this.ticketsPorPrioridad = ticketsPorPrioridad;
    }

    public Map<String, Long> getTicketsPorTecnico() {
        return ticketsPorTecnico;
    }

    public void setTicketsPorTecnico(Map<String, Long> ticketsPorTecnico) {
        this.ticketsPorTecnico = ticketsPorTecnico;
    }

    public double getPorcentajeResolucion() {
        return porcentajeResolucion;
    }

    public void setPorcentajeResolucion(double porcentajeResolucion) {
        this.porcentajeResolucion = porcentajeResolucion;
    }
}
