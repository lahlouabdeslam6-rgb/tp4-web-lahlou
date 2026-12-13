package ma.emsi.lahlou.tp4web.jsf;

import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import jakarta.faces.model.SelectItem;
import jakarta.faces.view.ViewScoped;
import jakarta.inject.Inject;
import jakarta.inject.Named;
import ma.emsi.lahlou.tp4web.llm.LlmClient;

import java.io.Serializable;
import java.util.List;

@Named
@ViewScoped
public class Bb implements Serializable {
    private String roleSysteme;
    private String question;
    private String reponse;
    private final StringBuilder conversation = new StringBuilder();

    @Inject
    private LlmClient llmClient;

    public String getRoleSysteme() {
        return roleSysteme;
    }

    public void setRoleSysteme(String roleSysteme) {
        this.roleSysteme = roleSysteme;
    }

    public boolean isRoleSystemeChangeable() {
        return conversation.isEmpty();
    }

    public String getQuestion() {
        return question;
    }

    public void setQuestion(String question) {
        this.question = question;
    }

    public String getReponse() {
        return reponse;
    }

    public void setReponse(String reponse) {
        this.reponse = reponse;
    }

    public String getConversation() {
        return conversation.toString();
    }

    public List<SelectItem> getRolesSysteme() {
        return List.of(
                new SelectItem("Réponds en français en t’appuyant sur les extraits pertinents. "
                        + "Indique si les extraits ne permettent pas de répondre à la question.", "Assistant RAG"),
                new SelectItem("Traduis chaque message français en anglais et chaque message anglais en français. "
                        + "Retourne uniquement la traduction, sans commentaire.",
                        "Traducteur Anglais-Français"),
                new SelectItem("Tu proposes les principaux lieux à visiter dans la destination demandée.",
                        "Guide touristique")
        );
    }

    public void envoyer() {
        FacesContext facesContext = FacesContext.getCurrentInstance();
        if (question == null || question.isBlank()) {
            facesContext.addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR,
                    "Question vide", "Saisissez une question."));
            return;
        }

        try {
            if (conversation.isEmpty()) {
                llmClient.setSystemRole(roleSysteme);
            }
            reponse = llmClient.envoyerRequete(question);
            conversation.append("== Utilisateur :\n").append(question)
                    .append("\n== Serveur :\n").append(reponse).append('\n');
        } catch (IllegalStateException e) {
            facesContext.addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR,
                    "Client Gemini", e.getMessage()));
        } catch (RuntimeException e) {
            facesContext.addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR,
                    "Client Gemini", "L’appel à Gemini a échoué. Réessayez dans un instant."));
        }
    }

    public String nouveauChat() {
        return "index?faces-redirect=true";
    }
}
