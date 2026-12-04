package br.edu.fatec.pijava.config;

import br.edu.fatec.pijava.security.SessionInterceptor;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.*;

// Liga a proteção das rotas e a navegação da interface ao Spring MVC.
@Configuration
public class WebConfig implements WebMvcConfigurer {
  private final SessionInterceptor sessions;

  public WebConfig(SessionInterceptor sessions) {
    this.sessions = sessions;
  }

  @Override
  // Aplica a verificação de sessão às rotas /api.
  public void addInterceptors(InterceptorRegistry registry) {
    registry.addInterceptor(sessions).addPathPatterns("/api/**");
  }

  @Override
  // Devolve a interface React ao abrir uma página diretamente.
  public void addViewControllers(ViewControllerRegistry registry) {
    for (String path :
        new String[] {
          "/estoque",
          "/produtos",
          "/estoque/consulta",
          "/entradas",
          "/alertas",
          "/requisicoes",
          "/nova-requisicao",
          "/minhas-requisicoes",
          "/pendentes",
          "/historico",
          "/relatorios",
          "/administracao",
          "/usuarios",
          "/setores"
        }) registry.addViewController(path).setViewName("forward:/index.html");
  }
}
