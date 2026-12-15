/*
 *  Desenvolvido pela equipe Super-Bits.com CNPJ 20.019.971/0001-90

 */
package com.super_bits.modulosSB.webPaginas.JSFManagedBeans.formularios;

import com.super_bits.modulosSB.SBCore.ConfigGeral.SBCore;
import com.super_bits.modulosSB.webPaginas.util.UtilSBWP_JSFTools;
import java.lang.ref.WeakReference;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.TimeUnit;
import javax.faces.context.FacesContext;
import javax.servlet.http.HttpSession;
import org.coletivojava.fw.api.tratamentoErros.FabErro;

/**
 * Monitora o sinal de vida de uma view e, quando a página expira, encerra a
 * view oficialmente via Mojarra (disparando o @PreDestroy).
 *
 * A regra de expiração (quanto tempo falta) pertence à página: este monitor
 * apenas agenda, verifica e encerra.
 *
 * Todas as views compartilham uma única thread daemon; cada uma agenda aqui a
 * sua própria verificação.
 */
public class MonitorVidaView {

    private static final ScheduledExecutorService AGENDADOR = Executors.newScheduledThreadPool(1, r -> {
        Thread t = new Thread(r, "SB-MonitorVidaView");
        t.setDaemon(true);
        return t;
    });

    // referência fraca: o monitor agendado não impede o GC da página
    private final WeakReference<ComoPaginaViewScoped> refPagina;
    private volatile ScheduledFuture<?> verificacaoAgendada;
    private volatile boolean encerrado = false;
    // true quando a própria página chamou parar() — ou seja, o @PreDestroy rodou
    private volatile boolean paradoPelaPagina = false;
    private HttpSession sessao;

    public MonitorVidaView(ComoPaginaViewScoped pPagina) {
        refPagina = new WeakReference<>(pPagina);
    }

    /**
     * Deve ser chamado dentro de uma requisição JSF: captura a sessão, que não
     * existe na thread do monitor. A view é localizada depois pelo
     * paginaInstanciaID (sobrevive à serialização da sessão).
     *
     * @return true se o monitoramento foi iniciado
     */
    public boolean iniciar() {
        ComoPaginaViewScoped pagina = refPagina.get();
        FacesContext fc = FacesContext.getCurrentInstance();
        if (pagina == null || fc == null) {
            return false;
        }
        sessao = (HttpSession) fc.getExternalContext().getSession(false);
        agendar(pagina.getMsRestantesParaExpirar());
        return true;
    }

    public boolean isAtivo() {
        return !encerrado && verificacaoAgendada != null;
    }

    /**
     * Chamado pela página no fecharPagina() (@PreDestroy).
     */
    public synchronized void parar() {
        paradoPelaPagina = true;
        encerrado = true;
        if (verificacaoAgendada != null) {
            verificacaoAgendada.cancel(false);
            verificacaoAgendada = null;
        }
    }

    private synchronized void agendar(long pDelayMs) {
        if (encerrado) {
            return;
        }
        verificacaoAgendada = AGENDADOR.schedule(this::verificar, Math.max(0, pDelayMs), TimeUnit.MILLISECONDS);
    }

    /**
     * Executa na thread do monitor (sem FacesContext).
     */
    private void verificar() {
        ComoPaginaViewScoped pagina = refPagina.get();
        if (pagina == null || encerrado) {
            return;
        }
        try {
            long restanteMs = pagina.getMsRestantesParaExpirar();
            if (restanteMs > 0) {
                agendar(restanteMs); // houve sinal de vida: reagenda para a nova expiração
            } else {
                encerrarView(pagina);
            }
        } catch (Throwable t) {
            SBCore.RelatarErro(FabErro.SOLICITAR_REPARO, "Erro no monitor de vida da view", t);
        }
    }

    private void encerrarView(ComoPaginaViewScoped pPagina) {
        encerrado = true;
        String identificacao = pPagina.getClass().getSimpleName() + " [" + pPagina.getPaginaInstanciaID() + "]";
        SBCore.soutInfoDebug("View " + identificacao + " sem sinal de vida há mais de "
                + pPagina.getMsRestantesParaExpirar() + "s, encerrando via Mojarra");

        HttpSession sessaoView = sessao;
        sessao = null;
        UtilSBWP_JSFTools.destruirViewViaMojarra(sessaoView, pPagina.getPaginaInstanciaID());

        if (!paradoPelaPagina) {
            // Mojarra não disparou o @PreDestroy (bean não é @ViewScoped, impl diferente, etc.)
            SBCore.soutInfoDebug("@PreDestroy NÃO foi disparado pelo Mojarra para " + identificacao + ", fechando manualmente");
            pPagina.fecharPagina();
        }
    }

    /**
     * Chamar no ServletContextListener.contextDestroyed (evita vazar a thread
     * entre redeploys).
     */
    public static void encerrarAgendador() {
        AGENDADOR.shutdownNow();
    }
}
