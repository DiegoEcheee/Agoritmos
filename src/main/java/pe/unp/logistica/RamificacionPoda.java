package pe.unp.logistica;
import java.util.*;
public class RamificacionPoda {
    final int[][] d;
    int mejor,nodos,podas,completas;
    List<Integer> mejorRuta;
    RamificacionPoda(int[][] d){
        this.d=d;mejorRuta=new ArrayList<>();for(int i=0;i<d.length;i++)mejorRuta.add(i);mejor=costo(mejorRuta);
    }
    int costo(List<Integer> p){int c=0;for(int i=1;i<p.size();i++)c+=d[p.get(i-1)][p.get(i)];return c+d[p.get(p.size()-1)][0];}
    String ruta(List<Integer> p){return String.join(" -> ",p.stream().map(Dijkstra::nombre).toList());}
    // Prim sobre el subgrafo de ciudades pendientes.
    int mst(Set<Integer> U){
        if(U.size()<2)return 0;
        Set<Integer> rem=new HashSet<>(U),visitados=new HashSet<>();
        int primero=rem.iterator().next();rem.remove(primero);visitados.add(primero);
        int suma=0;
        while(!rem.isEmpty()){
            int min=Integer.MAX_VALUE,b=-1;
            for(int i:visitados)for(int j:rem)if(d[i][j]<min){min=d[i][j];b=j;}
            suma+=min;rem.remove(b);visitados.add(b);
        }
        return suma;
    }
    int cota(int ultimo,Set<Integer> U,int c){
        if(U.isEmpty())return c+d[ultimo][0];
        int entrada=U.stream().mapToInt(v->d[ultimo][v]).min().orElseThrow();
        int salida=U.stream().mapToInt(v->d[v][0]).min().orElseThrow();
        return c+mst(U)+entrada+salida;
    }
    void explorar(List<Integer> P,Set<Integer> U,int c){
        nodos++;int u=P.get(P.size()-1);
        if(U.isEmpty()){
            completas++;int total=c+d[u][0];
            System.out.println("Completa "+ruta(P)+" -> A = "+total);
            if(total<mejor){mejor=total;mejorRuta=new ArrayList<>(P);System.out.println("  Nuevo incumbente: "+mejor);}
            return;
        }
        int li=cota(u,U,c);
        if(li>=mejor){podas++;System.out.println(ruta(P)+" | LI="+li+" >= "+mejor+" | PODAR");return;}
        System.out.println(ruta(P)+" | LI="+li+" < "+mejor+" | EXPLORAR");
        List<Integer> candidatos=new ArrayList<>(U);candidatos.sort(Comparator.comparingInt(v->d[u][v]));
        for(int v:candidatos){
            List<Integer> p2=new ArrayList<>(P);p2.add(v);Set<Integer> u2=new HashSet<>(U);u2.remove(v);
            explorar(p2,u2,c+d[u][v]);
        }
    }
    static int fuerzaBruta(int[][] d,int u,Set<Integer> U,int c){
        if(U.isEmpty())return c+d[u][0];int menor=Integer.MAX_VALUE;
        for(int v:U){Set<Integer> restante=new HashSet<>(U);restante.remove(v);menor=Math.min(menor,fuerzaBruta(d,v,restante,c+d[u][v]));}
        return menor;
    }
    public static void demostracion(){
        System.out.println("\n--- UNIDAD IV | RAMIFICACIÓN Y PODA ---");
        int[][] d={{0,10,15,20},{10,0,35,25},{15,35,0,30},{20,25,30,0}};
        RamificacionPoda b=new RamificacionPoda(d);
        System.out.println("Incumbente inicial: "+b.ruta(b.mejorRuta)+" -> A = "+b.mejor+" km");
        Set<Integer> U=new HashSet<>(List.of(1,2,3));b.explorar(List.of(0),U,0);
        System.out.println("Ruta óptima: "+b.ruta(b.mejorRuta)+" -> A = "+b.mejor+" km");
        System.out.println("Nodos: "+b.nodos+"; podas: "+b.podas+"; rutas completadas: "+b.completas);
        int exacto=fuerzaBruta(d,0,U,0);System.out.println("Fuerza bruta (6 permutaciones): "+exacto+" km");
        if(b.mejor!=80||b.mejor!=exacto)throw new IllegalStateException("Prueba TSP falló");
    }
}
