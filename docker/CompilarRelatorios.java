import java.io.File;
import net.sf.jasperreports.engine.JasperCompileManager;

public class CompilarRelatorios {
    public static void main(String[] args) throws Exception {
        for (String modelo : args) {
            String nome = new File(modelo).getName().replace(".jrxml", ".jasper");
            JasperCompileManager.compileReportToFile(modelo, "classes/br/edu/etep/pfc/relatorios/" + nome);
        }
    }
}
