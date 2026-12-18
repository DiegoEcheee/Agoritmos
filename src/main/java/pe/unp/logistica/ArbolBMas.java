package pe.unp.logistica;
import java.util.*;

/** Árbol de orden 4: 3 claves máximo por nodo. Hojas enlazadas. */
public class ArbolBMas {
    static final int MAX=3;
    static class Nodo {
        final boolean hoja;
        final List<Integer> claves=new ArrayList<>();
        final List<Nodo> hijos=new ArrayList<>();
        Nodo siguiente;
        Nodo(boolean hoja){this.hoja=hoja;}
    }
    record Division(int separador,Nodo derecho){}
    private Nodo raiz=new Nodo(true);
    private static Nodo hoja(Integer... claves){Nodo n=new Nodo(true);n.claves.addAll(Arrays.asList(claves));return n;}
    // Carga inicial con la misma distribución de hojas del ejemplo manual.
    static ArbolBMas caso(){
        ArbolBMas a=new ArbolBMas();
        Nodo l=hoja(10,20), m=hoja(30,40,50), r=hoja(60,70,80);
        l.siguiente=m;m.siguiente=r;
        a.raiz=new Nodo(false);a.raiz.claves.addAll(List.of(30,60));a.raiz.hijos.addAll(List.of(l,m,r));
        return a;
    }
    static int rama(Nodo n,int clave){
        int i=0; while(i<n.claves.size() && clave>=n.claves.get(i)) i++;return i;
    }
    Nodo localizar(int clave, boolean traza){
        Nodo n=raiz; int visitas=0;
        while(!n.hoja){
            visitas++; int i=rama(n,clave);
            if(traza)System.out.println("Nodo interno "+n.claves+" -> hijo "+(i+1));
            n=n.hijos.get(i);
        }
        if(traza)System.out.println("Hoja "+n.claves+"; nodos visitados: "+(visitas+1));
        return n;
    }
    boolean buscar(int clave,boolean traza){return localizar(clave,traza).claves.contains(clave);}
    void insertar(int clave){
        if(buscar(clave,false))return;
        Division d=insertar(raiz,clave);
        if(d!=null){
            Nodo nuevo=new Nodo(false);nuevo.claves.add(d.separador());nuevo.hijos.add(raiz);nuevo.hijos.add(d.derecho());raiz=nuevo;
        }
    }
    Division insertar(Nodo n,int clave){
        if(n.hoja){
            int i=Collections.binarySearch(n.claves,clave);n.claves.add(-i-1,clave);
        }else{
            int i=rama(n,clave);Division d=insertar(n.hijos.get(i),clave);
            if(d!=null){n.claves.add(i,d.separador());n.hijos.add(i+1,d.derecho());}
        }
        if(n.claves.size()<=MAX)return null;
        int mitad=n.claves.size()/2;Nodo derecho=new Nodo(n.hoja);
        int separador=n.claves.get(mitad);
        if(n.hoja){
            derecho.claves.addAll(n.claves.subList(mitad,n.claves.size()));n.claves.subList(mitad,n.claves.size()).clear();
            derecho.siguiente=n.siguiente;n.siguiente=derecho;
        }else{
            derecho.claves.addAll(n.claves.subList(mitad+1,n.claves.size()));n.claves.subList(mitad,n.claves.size()).clear();
            derecho.hijos.addAll(n.hijos.subList(mitad+1,n.hijos.size()));n.hijos.subList(mitad+1,n.hijos.size()).clear();
        }
        return new Division(separador,derecho);
    }
    List<Integer> rango(int desde,int hasta){
        List<Integer> encontrados=new ArrayList<>();
        if(desde>hasta)return encontrados;
        for(Nodo n=localizar(desde,false);n!=null;n=n.siguiente)
            for(int k:n.claves){if(k>hasta)return encontrados;if(k>=desde)encontrados.add(k);}
        return encontrados;
    }
    void hojas(){
        Nodo n=raiz;while(!n.hoja)n=n.hijos.get(0);
        System.out.print("Hojas: ");for(;n!=null;n=n.siguiente)System.out.print(n.claves+(n.siguiente!=null?" -> ":"\n"));
    }
    public static void demostracion(){
        System.out.println("\n--- UNIDAD I | ÁRBOL B+ ---");
        ArbolBMas a=caso();System.out.println("Raíz: "+a.raiz.claves);a.hojas();
        System.out.println("Buscar código 50: "+(a.buscar(50,true)?"ENCONTRADO":"NO ENCONTRADO"));
        a.insertar(45);System.out.println("Después de insertar 45, raíz: "+a.raiz.claves);a.hojas();
        List<Integer> rango=a.rango(40,70);System.out.println("Rango [40,70]: "+rango);
        if(!rango.equals(List.of(40,45,50,60,70)) || a.buscar(99,false))throw new IllegalStateException("Prueba B+ falló");
        // Verificación adicional: crear árbol desde vacío, insertar claves desordenadas.
        ArbolBMas test=new ArbolBMas();List<Integer> ks=new ArrayList<>();for(int i=0;i<1000;i++)ks.add(i);
        Collections.shuffle(ks,new Random(42));for(int k:ks)test.insertar(k);
        for(int k=0;k<1000;k++)if(!test.buscar(k,false))throw new IllegalStateException("Clave perdida");
        if(test.rango(100,200).size()!=101)throw new IllegalStateException("Rango incorrecto");
        System.out.println("Verificación: búsqueda, división y rango correctos; 1000 inserciones comprobadas.");
    }
}
