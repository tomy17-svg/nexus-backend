package com.nexus.backend.service;
import com.nexus.backend.entity.Usuario;
import com.nexus.backend.exception.BusinessException;
import org.springframework.http.HttpStatus;
import java.time.LocalDate;
public final class PerfilRules {
    private PerfilRules() {}
    private static final java.util.Set<String> ZONAS = cargarZonas();
    private static java.util.Set<String> cargarZonas(){
      try(var stream=PerfilRules.class.getResourceAsStream("/zonas.tsv"); var reader=new java.io.BufferedReader(new java.io.InputStreamReader(stream,java.nio.charset.StandardCharsets.UTF_8))){return reader.lines().collect(java.util.stream.Collectors.toUnmodifiableSet());}
      catch(java.io.IOException e){throw new IllegalStateException("No se pudo cargar el anexo de zonas",e);}
    }
    public static boolean correo(String v) { return v != null && v.length() <= 100 && v.matches("(?i)[^\\s@]+@(?:duoc\\.cl|profesor\\.duoc\\.cl|gmail\\.com)"); }
    public static boolean run(String v) {
        if(v == null || !v.matches("[0-9]{6,8}[0-9kK]")) return false;
        int sum=0, factor=2;
        for(int i=v.length()-2;i>=0;i--){sum+=(v.charAt(i)-'0')*factor;factor=factor==7?2:factor+1;}
        int d=11-sum%11; char dv=d==11?'0':d==10?'K':(char)('0'+d);
        return Character.toUpperCase(v.charAt(v.length()-1))==dv;
    }
    private static boolean texto(String v,int max){return v!=null&&!v.isBlank()&&v.length()<=max;}
    public static void aplicar(Usuario u,String run,String apellidos,LocalDate fecha,String region,String comuna,String direccion) {
        if(!run(run)||!texto(apellidos,100)||!texto(region,100)||!texto(comuna,100)||!texto(direccion,300)||!ZONAS.contains(region+"\t"+comuna)|| (fecha!=null&&fecha.isAfter(LocalDate.now()))) throw new BusinessException(HttpStatus.BAD_REQUEST,"Revisa RUN, apellidos, fecha, región, comuna y dirección.");
        u.setRun(run.toUpperCase());u.setApellidos(apellidos.trim());u.setFechaNacimiento(fecha);u.setRegion(region);u.setComuna(comuna);u.setDireccion(direccion.trim());
    }
}
