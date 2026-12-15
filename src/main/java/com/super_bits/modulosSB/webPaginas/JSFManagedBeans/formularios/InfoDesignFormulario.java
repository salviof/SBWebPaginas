/*
 *  Desenvolvido pela equipe Super-Bits.com CNPJ 20.019.971/0001-90

 */
package com.super_bits.modulosSB.webPaginas.JSFManagedBeans.formularios;

import com.google.common.collect.Lists;
import com.super_bits.modulosSB.SBCore.ConfigGeral.CarameloCode;
import com.super_bits.modulosSB.SBCore.ConfigGeral.SBCore;
import com.super_bits.modulosSB.SBCore.UtilGeral.view.UtilCRCLayoutComponenteEmTelas;

import com.super_bits.modulosSB.SBCore.modulos.fabrica.ComoFabricaAcoes;
import com.super_bits.modulosSB.SBCore.modulos.objetos.InfoCampos.campo.ItfCampoExibicaoFormulario;
import com.super_bits.modulosSB.SBCore.modulos.objetos.InfoCampos.campo.ItfGrupoCampos;
import com.super_bits.modulosSB.SBCore.modulos.view.fabricasCompVisual.componentes.FabCompVisualBotaoAcao;
import com.super_bits.modulosSB.SBCore.modulos.view.telas.ItfTelaUsuario;
import com.super_bits.modulosSB.SBCore.modulos.view.telas.LayoutComponentesEmTela;
import com.super_bits.modulosSB.SBCore.modulos.view.telas.LayoutComponentesEmTelaComGrupoDeAcoes;
import com.super_bits.modulosSB.SBCore.modulos.view.modeloFormulario.ModeloPagina;
import com.super_bits.modulosSB.webPaginas.JSFManagedBeans.formularios.interfaces.ItfB_Pagina;
import com.super_bits.modulosSB.webPaginas.controller.sessao.TelaWP;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.coletivojava.fw.api.tratamentoErros.FabErro;
import com.super_bits.modulosSB.SBCore.modulos.Controller.Interfaces.acoes.ComoAcaoDoSistema;
import com.super_bits.modulosSB.SBCore.modulos.view.telas.layout.ItfColunaTela;
import com.super_bits.modulosSB.SBCore.modulos.view.telas.layout.ItfLayoutComponentesEmTela;
import com.super_bits.modulosSB.SBCore.modulos.view.telas.layout.ItfLayoutComponentesEmTelaComGrupoDeAcoes;

/**
 *
 * @author desenvolvedor
 */
public class InfoDesignFormulario {

    private ModeloPagina modeloPrincipal;
    private Map<ComoFabricaAcoes, ModeloPagina> modelosSecundarios;
    private Map<ComoFabricaAcoes, List<String>> areasDeAtualizacao;
    private Map<String, ItfLayoutComponentesEmTela> componentesEmExibixao;
    private final ItfB_Pagina pagina;
    private Map<String, ItfLayoutComponentesEmTela> mapaLayoutPorIdentificacao;
    private ItfTelaUsuario telaUsuario;

    public InfoDesignFormulario(ItfB_Pagina pPagina, ItfTelaUsuario pTipoTela) {
        pagina = pPagina;

        telaUsuario = pTipoTela;
        if (telaUsuario == null) {
            telaUsuario = new TelaWP(true);
        }
    }

    public List<ItfLayoutComponentesEmTela> getLayoutsGerados() {
        if (mapaLayoutPorIdentificacao == null) {
            return new ArrayList<>();
        }
        return Lists.newArrayList(mapaLayoutPorIdentificacao.values());
    }

    public ModeloPagina getModeloSecundario(ComoFabricaAcoes pAcao) {
        return modelosSecundarios.get(pAcao);
    }

    public void alterarModelo() {

    }

    public synchronized ItfLayoutComponentesEmTelaComGrupoDeAcoes gerarLayout(ItfGrupoCampos pGrupoCampo, List<ComoAcaoDoSistema> pAcoes) {
        String identificacao = UtilCRCLayoutComponenteEmTelas.gerarIDLayout(pGrupoCampo);
        if (!isExisteLayout(identificacao)) {
            ItfLayoutComponentesEmTela layout = gerarNovoLayout((List) pGrupoCampo.getCampos(), pAcoes, identificacao);
            return (LayoutComponentesEmTelaComGrupoDeAcoes) layout;
        } else {
            return (LayoutComponentesEmTelaComGrupoDeAcoes) mapaLayoutPorIdentificacao.get(identificacao);
        }
    }

    public LayoutComponentesEmTela gerarLayoutGrid(ItfGrupoCampos pGrupoCampo) {
        if (pGrupoCampo == null) {
            return null;
        }
        return (LayoutComponentesEmTela) gerarLayout(pGrupoCampo);
    }

    public synchronized ItfLayoutComponentesEmTela gerarLayout(ItfGrupoCampos pGrupoCampo) {
        try {
            if (pGrupoCampo == null) {
                throw new UnsupportedOperationException("Tentativa de gerar um layout com grupo campo nulo");
            }
            String identificacao = UtilCRCLayoutComponenteEmTelas.gerarIDLayout(pGrupoCampo);
            if (!isExisteLayout(identificacao)) {
                ItfLayoutComponentesEmTela layout = gerarNovoLayout((List) pGrupoCampo.getCampos(), new ArrayList(), identificacao);
                return layout;
            } else {
                return mapaLayoutPorIdentificacao.get(identificacao);
            }
        } catch (Throwable t) {
            SBCore.RelatarErro(FabErro.SOLICITAR_REPARO, "Erro gerando layout de componente em tela" + pGrupoCampo, t);
            return null;
        }
    }

    private ItfLayoutComponentesEmTela gerarNovoLayout(
            List<ItfCampoExibicaoFormulario> campos, List<ComoAcaoDoSistema> pAcoes,
            String pIdentificacao) {
        try {

            if (mapaLayoutPorIdentificacao == null) {
                mapaLayoutPorIdentificacao = new HashMap<>();
            }

            if (isExisteLayout(pIdentificacao)) {
                return mapaLayoutPorIdentificacao.get(pIdentificacao);
            } else {

                if (telaUsuario == null) {
                    throw new UnsupportedOperationException("O Tipo da tela não pôde ser recuperado");
                }
                ItfLayoutComponentesEmTela novoLayout = CarameloCode.getServicoVisualizacao().getLayout(campos, pAcoes, FabCompVisualBotaoAcao.ICONE, telaUsuario.getTipoTela(), pIdentificacao, true);

                // UtilCRCLayoutComponenteEmTelas.gerarLayoutColunasComAcao(campos, pAcoes, FabCompVisualBotaoAcao.ICONE, telaUsuario.getTipoTela(), pIdentificacao, true);
                adicionarLayout(pIdentificacao, novoLayout);

            }
        } catch (Throwable t) {
            SBCore.RelatarErro(FabErro.SOLICITAR_REPARO, "Erro criando layout de colunas para componentes id:" + pIdentificacao, t);
        }
        return mapaLayoutPorIdentificacao.get(pIdentificacao);

    }

    private boolean isExisteLayout(String pIdentificacao) {

        if (mapaLayoutPorIdentificacao == null) {
            return false;
        }
        return mapaLayoutPorIdentificacao.get(pIdentificacao) != null;
    }

    public ItfColunaTela getColunaLayoutByNomeCampoCompletoComGrupo(String pNomeCampo) {
        try {
            if (pNomeCampo == null || pNomeCampo.isEmpty()) {
                if (SBCore.isEmModoDesenvolvimento()) {
                    System.out.println("Tentativa de obter as propriedades da coluna envioando um nome de coluna nulo");
                }
                return null;
            }
            String[] partes = pNomeCampo.split("\\.");
            String identificador = partes[0] + "." + partes[1];
            ItfLayoutComponentesEmTela layoyt = mapaLayoutPorIdentificacao.get(identificador);
            if (layoyt == null) {
                throw new UnsupportedOperationException("O layoyt não foi encontrado" + identificador);
            }
            String nome = pNomeCampo.replace(identificador + ".", "");
            return layoyt.getColunaByNome(nome);

        } catch (Throwable t) {
            SBCore.RelatarErro(FabErro.SOLICITAR_REPARO, "Erro obtendo coluna por nome do campo" + pNomeCampo, t);
            return null;
        }

    }

    public ItfColunaTela getUltimaColunaDoLayoyt(String pNomeLayout) {

        String[] partes = pNomeLayout.split("\\.");
        String identificador = partes[0];
        ItfLayoutComponentesEmTela layoyt = mapaLayoutPorIdentificacao.get(identificador);
        return layoyt.getUltimaColuna();

    }

    private ItfLayoutComponentesEmTela adicionarLayout(String pIdentificacaoLayout, ItfLayoutComponentesEmTela pLayout) {
        ItfLayoutComponentesEmTela layout = mapaLayoutPorIdentificacao.get(pIdentificacaoLayout);
        if (layout != null) {
            return mapaLayoutPorIdentificacao.get(pIdentificacaoLayout);
        } else {

            mapaLayoutPorIdentificacao.put(pIdentificacaoLayout, pLayout);

            return mapaLayoutPorIdentificacao.get(pIdentificacaoLayout);
        }

    }

}
