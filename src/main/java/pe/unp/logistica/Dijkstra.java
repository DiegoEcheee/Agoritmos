package pe.unp.logistica;
import java.util.*;
public class Dijkstra {
    record Arista(int destino,int peso){}
    record Estado(int v,int d){}
    static final int INF=Integer.MAX_VALUE/4;
    static String nombre(int i){return String.valueOf((char)('A'+i));}
    static void conectar(List<List<Arista>> g,int u,int v,int w){
        if(w<0)throw new IllegalArgumentException("Dijkstra requiere pesos no negativos");
        g.get(u).add(new Arista(v,w));g.get(v).add(new Arista(u,w));
    }
    static String formato(int[] d){StringJoiner s=new StringJoiner("  ");for(int x:d)s.add(x==INF?"∞":String.valueOf(x));return s.toString();}
    static int[] resolver(List<List<Arista>> g,int origen,int[] pred,boolean traza){
        int[] d=new int[g.size()];Arrays.fill(d,INF);Arrays.fill(pred,-1);d[origen]=0;
        PriorityQueue<Estado> q=new PriorityQueue<>(Comparator.comparingInt(Estado::d).thenComparingInt(Estado::v));
        q.add(new Estado(origen,0));if(traza)System.out.println("Inicial: "+formato(d));
        while(!q.isEmpty()){
            Estado e=q.poll();int u=e.v();if(e.d()!=d[u])continue;
            for(Arista a:g.get(u)){
                int candidato=d[u]+a.peso();
                // Relajación: mejorar la distancia y guardar el predecesor.
                if(candidato<d[a.destino()]){
                    d[a.destino()]=candidato;pred[a.destino()]=u;q.add(new Estado(a.destino(),candidato));
                }
            }
            if(traza)System.out.println("Procesado "+nombre(u)+": "+formato(d));
        }
        return d;
    }
    public static void demostracion(){
        System.out.println("\n--- UNIDAD II | DIJKSTRA ---");
        List<List<Arista>> g=new ArrayList<>();for(int i=0;i<5;i++)g.add(new ArrayList<>());
        int[][] edges={{0,1,4},{0,2,2},{1,2,1},{1,3,5},{2,3,8},{2,4,10},{3,4,2},{1,4,9}};
        for(int[] e:edges)conectar(g,e[0],e[1],e[2]);
        System.out.println("Distancias a A B C D E (km)");
        int[] pred=new int[5],d=resolver(g,0,pred,true);
        List<String> ruta=new ArrayList<>();
        for(int v=4;v!=-1;v=pred[v])ruta.add(nombre(v));Collections.reverse(ruta);
        System.out.println("Camino óptimo: "+String.join(" -> ",ruta)+" = "+d[4]+" km");
        if(!Arrays.equals(d,new int[]{0,3,2,8,10})||!ruta.equals(List.of("A","C","B","D","E")))throw new IllegalStateException("Prueba Dijkstra falló");
    }
}
