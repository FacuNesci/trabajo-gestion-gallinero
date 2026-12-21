package com.gallinero.dto;

/**
 * DTO de salida para una fila de la vista de estado sanitario de lotes.
 */
public class EstadoSanitarioLoteDTO {

    private Integer nroLote;
    private Integer cantidadGallinasInicial;
    private Integer cantGallinasActual;
    private Integer eventosBaja;
    private Integer totalBajas;

    /**
     * Constructor por defecto.
     */
    public EstadoSanitarioLoteDTO() {
    }

    /**
     * Construye un DTO con los valores de una fila de la vista.
     *
     * @param nroLote                 Número de lote.
     * @param cantidadGallinasInicial Cantidad inicial de gallinas.
     * @param cantGallinasActual      Cantidad actual de gallinas.
     * @param eventosBaja             Cantidad de eventos de baja registrados.
     * @param totalBajas              Total de gallinas dadas de baja.
     */
    public EstadoSanitarioLoteDTO(Integer nroLote, Integer cantidadGallinasInicial,
                                  Integer cantGallinasActual, Integer eventosBaja, Integer totalBajas) {
        this.nroLote = nroLote;
        this.cantidadGallinasInicial = cantidadGallinasInicial;
        this.cantGallinasActual = cantGallinasActual;
        this.eventosBaja = eventosBaja;
        this.totalBajas = totalBajas;
    }

    public Integer getNroLote() {
        return nroLote;
    }

    public void setNroLote(Integer nroLote) {
        this.nroLote = nroLote;
    }

    public Integer getCantidadGallinasInicial() {
        return cantidadGallinasInicial;
    }

    public void setCantidadGallinasInicial(Integer cantidadGallinasInicial) {
        this.cantidadGallinasInicial = cantidadGallinasInicial;
    }

    public Integer getCantGallinasActual() {
        return cantGallinasActual;
    }

    public void setCantGallinasActual(Integer cantGallinasActual) {
        this.cantGallinasActual = cantGallinasActual;
    }

    public Integer getEventosBaja() {
        return eventosBaja;
    }

    public void setEventosBaja(Integer eventosBaja) {
        this.eventosBaja = eventosBaja;
    }

    public Integer getTotalBajas() {
        return totalBajas;
    }

    public void setTotalBajas(Integer totalBajas) {
        this.totalBajas = totalBajas;
    }
}
