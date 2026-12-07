package org.example;
import io.javalin.Javalin;
import io.javalin.websocket.WsContext;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import io.javalin.http.staticfiles.Location;
//TIP To <b>Run</b> code, press <shortcut actionId="Run"/> or
// click the <icon src="AllIcons.Actions.Execute"/> icon in the gutter.
public class Main {

    public static final Map<String,Set<WsContext>> tables = new ConcurrentHashMap<>();
    public static void main(String[] args) {
        Javalin app = Javalin.create(config ->
        {
            config.staticFiles.add("/Public",Location.CLASSPATH);
        });
        app.get("/",ctx -> ctx.result("TableBuzz is live"));

        app.ws("/ws/table/{table}",ws ->{
            ws.onConnect(ctx ->
            {
                String table = ctx.pathParam("table");
                tables.computeIfAbsent(table, t -> ConcurrentHashMap.newKeySet()).add(ctx);
                System.out.println("A phone connected at table "+table);
                ctx.send("Welcome to table "+table);
            });
            ws.onClose(ctx ->
            {
                String table = ctx.pathParam("table");
                Set<WsContext> phones = tables.get(table);
                if(phones!=null)
                {
                    phones.remove(ctx);
                }
                System.out.println("A phone left table "+table);
            });
        } );
        app.get("/table/{table}",ctx ->
        {
            String table = ctx.pathParam("table");
            ctx.redirect("/phone.html?table="+table);
        });
        app.get("/ready/{table}",ctx ->
        {
            String table = ctx.pathParam("table");
            int phone = sendtoTable("Your order is ready!!",table);
            ctx.result("Told  "+phone+" phone(s) at table "+table);
        });
        app.start(7070);
    }
    public static int sendtoTable(String message,String table)
    {
        Set<WsContext> phones = tables.get(table);
        if(phones==null)
        {
            return 0;
        }
        int sent =0;
        for(WsContext phone : phones)
        {
            phone.send(message);
            sent++;
        }
        return sent;
    }
}