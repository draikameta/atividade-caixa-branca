import java.util.Locale;

/** Mesma suíte executada separadamente contra original e revisado. */
public class TestesPedidos {
    private static int passou, falhou;
    private static String igual(double atual, double esperado) {
        return Double.isFinite(atual) && Math.abs(atual - esperado) < 0.000001 ? "PASSOU" : "FALHOU";
    }
    private static void registrar(String id, String observado, boolean ok) {
        if (ok) passou++; else falhou++;
        System.out.printf("%s | %s | %s%n", id, observado, ok ? "PASSOU" : "FALHOU");
    }
    private static void calculo(String id, String pagamento, double base, int parcelas, Double esperado) {
        try {
            double atual = new ProcessadorPedidos().calcularAcrescimo(pagamento, base, parcelas);
            registrar(id, Double.toString(atual), esperado != null && igual(atual, esperado).equals("PASSOU"));
        } catch (RuntimeException e) {
            registrar(id, e.getClass().getSimpleName(), esperado == null && e instanceof IllegalArgumentException);
        }
    }
    private static void pedido(String id, ProcessadorPedidos p, double[] precos, String pagamento, boolean vip, int parcelas, Double esperado) {
        try {
            boolean aprovado = p.processar(precos, pagamento, vip, parcelas);
            double total = p.getUltimoTotal();
            registrar(id, aprovado + "/" + total, esperado == null ? !aprovado && total == 0 : aprovado && igual(total, esperado).equals("PASSOU"));
        } catch (RuntimeException e) {
            registrar(id, e.getClass().getSimpleName() + "/" + p.getUltimoTotal(), esperado == null && e instanceof IllegalArgumentException && p.getUltimoTotal() == 0);
        }
    }
    private static ProcessadorPedidos novo() { return new ProcessadorPedidos(); }
    public static void main(String[] args) {
        Locale.setDefault(Locale.ROOT);
        calculo("CT01", "PIX",100,1,0.0);
        calculo("CT02", "CREDITO",100,2,8.0);
        calculo("CT03", "CREDITO",100,1,3.0);
        calculo("CT04", "BOLETO",100,1,null);
        calculo("CT05", null,100,1,null);
        pedido("CT06",novo(),new double[]{},"PIX",false,1,null);
        pedido("CT07",novo(),new double[]{50},"PIX",false,1,50.0);
        pedido("CT08",novo(),new double[]{-10},"PIX",false,1,null);
        pedido("CT09",novo(),new double[]{120},"PIX",true,1,108.0);
        pedido("CT10",novo(),new double[]{100},"CREDITO",false,2,108.0);
        pedido("CT11",novo(),new double[]{100},"CREDITO",false,1,103.0);
        ProcessadorPedidos anterior = novo();
        if (!anterior.processar(new double[]{150},"PIX",false,1) || anterior.getUltimoTotal()!=150) throw new AssertionError("Pré-condição CT12 não satisfeita");
        pedido("CT12",anterior,null,"PIX",false,1,null);
        pedido("CT13",novo(),new double[]{},null,false,1,null);
        pedido("CT14",novo(),new double[]{10,20,30},"PIX",false,1,60.0);
        pedido("CT15",novo(),new double[]{},"PIX",true,1,null);
        pedido("CT16",novo(),new double[]{100},"PIX",true,1,100.0);
        pedido("CT17",new ProcessadorPedidos(){ @Override public double calcularAcrescimo(String p,double s,int n){return Double.NaN;} },new double[]{50},"PIX",false,1,null);
        pedido("CT18",novo(),new double[]{Double.POSITIVE_INFINITY},"PIX",false,1,null);
        calculo("CT19","CREDITO",100,0,null);
        pedido("CT20",novo(),new double[]{100},"BOLETO",false,1,null);
        pedido("CT21",novo(),new double[]{200},"CREDITO",true,2,194.40);
        pedido("CT22",novo(),new double[]{Double.NaN},"PIX",false,1,null);
        pedido("CT23",novo(),new double[]{100},null,false,1,null);
        pedido("CT24",novo(),new double[]{0.1,0.2},"PIX",false,1,0.30);
        pedido("CT25",novo(),new double[]{100},"PIX",false,2,null);
        pedido("CT26",novo(),new double[]{100,-20},"PIX",false,1,null);
        pedido("CT27",novo(),new double[]{Double.MAX_VALUE,Double.MAX_VALUE},"PIX",false,1,null);
        System.out.printf("TOTAL: %d | PASSOU: %d | FALHOU: %d%n", passou+falhou, passou, falhou);
        if (falhou > 0) System.exit(1);
    }
}
