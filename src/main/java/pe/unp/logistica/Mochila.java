package pe.unp.logistica;
import java.util.*;
public class Mochila {
    record Lote(String nombre,int peso,int beneficio){}
    static int[][] resolver(Lote[] lotes,int W){
        int[][] dp=new int[lotes.length+1][W+1];
        for(int i=1;i<=lotes.length;i++){
            Lote x=lotes[i-1];
            for(int w=0;w<=W;w++){
                dp[i][w]=dp[i-1][w]; // excluir
                if(x.peso()<=w)dp[i][w]=Math.max(dp[i][w],x.beneficio()+dp[i-1][w-x.peso()]);
            }
        }
        return dp;
    }
    static List<Lote> recuperar(Lote[] lotes,int[][] dp,int W){
        List<Lote> elegidos=new ArrayList<>();
        for(int i=lotes.length,w=W;i>0;i--)if(dp[i][w]>dp[i-1][w]){
            Lote x=lotes[i-1];elegidos.add(x);w-=x.peso();
        }
        Collections.reverse(elegidos);return elegidos;
    }
    public static void demostracion(){
        System.out.println("\n--- UNIDAD III | MOCHILA 0/1 ---");
        Lote[] lotes={new Lote("A",6,30),new Lote("B",3,14),new Lote("C",4,16),new Lote("D",2,9)};
        int W=10;int[][] dp=resolver(lotes,W);
        System.out.println("Capacidad: "+W+" kg | columnas: 0..10");
        for(int i=0;i<dp.length;i++)System.out.println((i==0?"∅":lotes[i-1].nombre())+": "+Arrays.toString(dp[i]));
        List<Lote> seleccion=recuperar(lotes,dp,W);
        String nombres=String.join(", ",seleccion.stream().map(Lote::nombre).toList());
        int peso=seleccion.stream().mapToInt(Lote::peso).sum(),beneficio=dp[lotes.length][W];
        System.out.println("Seleccionados: "+nombres+"; peso: "+peso+" kg; beneficio: S/ "+beneficio);
        System.out.println("Voraz por beneficio/peso: A y B, S/ 44");
        if(beneficio!=46||peso!=10||!nombres.equals("A, C"))throw new IllegalStateException("Prueba mochila falló");
    }
}
