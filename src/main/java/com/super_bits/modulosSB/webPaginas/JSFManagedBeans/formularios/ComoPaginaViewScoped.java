/*
 *  Desenvolvido pela equipe Super-Bits.com CNPJ 20.019.971/0001-90

 */
package com.super_bits.modulosSB.webPaginas.JSFManagedBeans.formularios;

import com.super_bits.modulosSB.webPaginas.JSFManagedBeans.formularios.interfaces.ItfB_Pagina;
import java.io.Serializable;

/**
 *
 * @author salvio
 */
public interface ComoPaginaViewScoped extends ItfB_Pagina {

    public void registrarSinalDeVida();

    public int getLimiteInatividadeSegundos();

    public long getMsRestantesParaExpirar();

}
