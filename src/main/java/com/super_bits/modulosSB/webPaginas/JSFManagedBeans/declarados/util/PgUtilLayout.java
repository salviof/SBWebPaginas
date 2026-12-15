/*
 *  Desenvolvido pela equipe Super-Bits.com CNPJ 20.019.971/0001-90

 */
package com.super_bits.modulosSB.webPaginas.JSFManagedBeans.declarados.util;

import com.google.common.collect.Lists;
import com.super_bits.modulosSB.SBCore.UtilGeral.UtilCRCListas;
import com.super_bits.modulosSB.SBCore.modulos.objetos.acao.AcaoTransient;
import com.super_bits.modulosSB.SBCore.modulos.objetos.InfoCampos.campo.ItfGrupoCampos;
import com.super_bits.modulosSB.SBCore.modulos.view.telas.ColunaTela;
import com.super_bits.modulosSB.SBCore.modulos.view.telas.LayoutComponentesEmTela;
import com.super_bits.modulosSB.SBCore.modulos.view.telas.LayoutComponentesEmTelaComGrupoDeAcoes;
import com.super_bits.modulosSB.webPaginas.JSFManagedBeans.formularios.interfaces.ItfPaginaAtual;
import com.super_bits.modulosSB.SBCore.modulos.Controller.qualificadoresCDI.sessao.QlSessaoFacesContext;
import com.super_bits.modulosSB.webPaginas.controller.servletes.urls.parametrosURL.ParametroUrlInstanciado;
import java.io.Serializable;
import java.util.List;
import javax.enterprise.context.RequestScoped;
import javax.inject.Inject;
import javax.inject.Named;
import com.super_bits.modulosSB.SBCore.modulos.view.fabricasCompVisual.ComoComponenteVisualSB;
import com.super_bits.modulosSB.SBCore.modulos.Controller.Interfaces.acoes.ComoAcaoDoSistema;
import com.super_bits.modulosSB.SBCore.modulos.view.telas.layout.ItfColunaTela;
import com.super_bits.modulosSB.SBCore.modulos.view.telas.layout.ItfLayoutComponentesEmTela;

/**
 *
 * @author desenvolvedor
 */
@RequestScoped
@Named
public class PgUtilLayout implements Serializable {

    private static final List<ComoAcaoDoSistema> ACAO_SELECAO_REGISTRO = UtilCRCListas.gerarComoLista(new AcaoTransient("nomeAcao", "iconeAcao"));

    @Inject
    private ItfPaginaAtual paginaAtual;

    @Inject
    private PgUtil paginaUtil;

    @Deprecated
    public ItfLayoutComponentesEmTela gerarLayout(ItfGrupoCampos pGrupoCampo, List<ComoAcaoDoSistema> pAcoes) {
        if (pGrupoCampo == null) {
            throw new UnsupportedOperationException("o Grupo de campos para montagem da lista é nulo");
        }
        return getLayoutCamposComAcao(pGrupoCampo, pAcoes);
    }

    @Deprecated
    public ItfLayoutComponentesEmTela gerarLayout(ItfGrupoCampos pGrupoCampo, ComoAcaoDoSistema pAcoes) {
        if (pGrupoCampo == null) {
            throw new UnsupportedOperationException("o Grupo de campos para montagem da lista é nulo");
        }
        return getLayoutCamposComAcao(pGrupoCampo, Lists.newArrayList(pAcoes));
    }

    @Deprecated
    public ItfLayoutComponentesEmTela gerarLayout(ItfGrupoCampos pGrupoCampo) {
        return gerarLayoutGrupoCampo(pGrupoCampo);
    }

    public ItfLayoutComponentesEmTela gerarLayoutGrupoCampo(ItfGrupoCampos pGrupoCampo) {
        return paginaAtual.getInfoPagina().getComoFormularioWeb().getInfoLayout().gerarLayout(pGrupoCampo);
    }

    public ItfLayoutComponentesEmTela gerarLayoutGrupoCampoSeletorItem(ItfGrupoCampos pGrupoCampo) {
        return paginaAtual.getInfoPagina().getComoFormularioWeb().getInfoLayout().gerarLayout(pGrupoCampo, ACAO_SELECAO_REGISTRO);
    }

    public ItfLayoutComponentesEmTela getLayoutCamposComAcao(ItfGrupoCampos pGrupoCampo, List<ComoAcaoDoSistema> pAcoes) {

        return paginaAtual.getInfoPagina().getComoFormularioWeb().getInfoLayout().gerarLayout(pGrupoCampo, pAcoes);
    }

    @Deprecated
    public ItfColunaTela getColunaLayoutByNomeCampoCompletoComGrupo(String pNomeCampo) {
        return paginaAtual.getInfoPagina().getComoFormularioWeb().getInfoLayout().getColunaLayoutByNomeCampoCompletoComGrupo(pNomeCampo);
    }

    @Deprecated
    public ItfColunaTela getUltimaColunaDoLayoyt(String pNomeLayout) {
        return paginaAtual.getInfoPagina().getComoFormularioWeb().getInfoLayout().getUltimaColunaDoLayoyt(pNomeLayout);
    }

    @Deprecated
    public boolean verificaExisteLayout(String pNomeLayot) {

        return false;

    }

    public String gerarContainer12SeFalse(boolean condicao, String pContainerOriginaol) {
        return condicao ? pContainerOriginaol : "Container12";
    }

    public int numeroMaximoColunasNaTelaComponentePeso3() {
        int mx = getColunaMaximoNaTela();
        return (mx == 0 || mx <= 3) ? 1 : mx / 3;
    }

    public int numeroMaximoColunasDoComponentePeso3CondicionalAlternativo(boolean usarlternativo, int alternativo) {
        int max = getColunaMaximoNaTela();
        if (usarlternativo) {
            return alternativo;
        }
        if (alternativo > max) {
            return max;
        }

        return (max <= 3) ? 1 : max / 3;
    }

    public int numeroMaximoColunasDoComponentePeso3CondicionalAlternativo(boolean usarlternativo, int alternativo, int pTamanhoContainerPai) {
        int max = pTamanhoContainerPai;
        if (usarlternativo) {
            return alternativo;
        }
        if (alternativo > max) {
            return max;
        }

        return (max <= 3) ? 1 : max / 3;
    }

    public int numeroMaximoColunasDoComponentePeso2CondicionalAlternativo(boolean usarlternativo, int alternativo, int pTamanhoContainerPai) {
        int max = pTamanhoContainerPai;
        if (usarlternativo) {
            return alternativo;
        }
        if (alternativo > max) {
            return max;
        }

        return (max <= 2) ? 1 : max / 2;
    }

    public int numeroMaximoColunasDoComponentePeso2p2CondicionalAlternativo(boolean usarlternativo, int alternativo) {
        int max = getColunaMaximoNaTela();
        if (usarlternativo) {
            return alternativo;
        }
        if (alternativo > max) {
            return max;
        }
        Double colunas = max / 2.2;

        return (max <= 3)
                ? 1
                : colunas.intValue();
    }

    public int numeroMaximoColunasDoComponenteNaTela(ComoComponenteVisualSB pComponente) {
        int mx = getColunaMaximoNaTela();
        return (mx == 0 || pComponente.getPesoLargura() == 0) ? 1 : mx / pComponente.getPesoLargura();

    }

    private int numeroMaximotela;

    public int getColunaMaximoNaTela() {
        if (numeroMaximotela == 0) {
            numeroMaximotela = paginaUtil.getSessao().getTelaUsuario().getNumeroMaximoColunas();
            if (numeroMaximotela == 0) {
                return 1;
            }
        }
        return numeroMaximotela;
    }

    public boolean isUmaTelaMobile() {
        return paginaUtil.getSessao().getTelaUsuario().isUmMobile();
    }

    public boolean isUmaTelaDesktopReduzida() {
        return paginaUtil.getSessao().getTelaUsuario().getNumeroMaximoColunas() < 13;
    }

    public boolean isUmaTelaTablet() {
        return paginaUtil.getSessao().getTelaUsuario().isUmMobile();
    }

    private ContainerResponsivo calculosContainerResponsivo;

    public ContainerResponsivo getContainerResponsivo() {
        if (calculosContainerResponsivo == null) {
            calculosContainerResponsivo = new ContainerResponsivo(paginaUtil.getSessao().getTelaUsuario());
        }
        return calculosContainerResponsivo;
    }

}
