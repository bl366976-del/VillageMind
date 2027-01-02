package dev.villagemind.elyon;
import java.util.*;
/** Respostas inéditas a eventos da jukebox. Nunca reproduzir áudio comercial aqui. */
final class ElyonDiscs {
    record Response(String voice,String move,String opening,String closing,String coda){}
    static final Map<String,Response> ALL=new LinkedHashMap<>();
    static final Map<String,Response> LOCAL=Map.of(
      "villagemind:music.aldeia_que_respira",new Response("rest","listen_aldeia","Ouço o fole da forja entre duas janelas abertas.","Nunca pensei que sentiria falta do barulho da rua.","smile"),
      "villagemind:music.juramento_solar",new Response("yes","salute_juramento","Uma promessa desse tamanho precisa de mais de uma voz.","O que vale um juramento quando a música acaba?","gaze"),
      "villagemind:music.aurora_solar",new Response("surprise","spin_aurora","Vejam a cor que o amanhecer deixou nas cordas!","Hoje o Sol pediu bis. Quem sou eu para recusar?","bow"));
    static final Response OTHER=new Response("question","listen","Nunca ouvi esta. Me dá um compasso?","Ainda estou procurando um nome para essa sensação.","gaze");
    static {
        add("11","fear","listen","Está ouvindo a respiração? Fiquem perto.","Não aplaudam. Quero ouvir se os passos continuam.","afraid");
        add("13","surprise","gaze","Há uma caverna inteira dentro dessa caixa.","Olha só. Passei a música toda segurando o ar.","sigh");
        add("5","fear","afraid","Alguém juntou os cacos. Até os de som.","A última coisa que eu faria aí seria acender uma tocha.","listen");
        add("blocks","yes","dance","Uma volta, outra volta… Quem empilhou esses acordes sabia construir.","Agora entendi. A escada que a gente subiu era o refrão.","point");
        add("bounce","laugh","dance","Se eu perder uma bota, vocês continuam pulando!","Duas botas. Um milagre de alfaiataria.","adjust");
        add("cat","love","smile","Parece um bichinho escolhendo em que colo vai dormir.","Ele escolheu o meu. Não ousem me levantar.","wink");
        add("chirp","laugh","spin","Essa pede uma saia que abra feito um sino.","A bainha ainda está dançando. Viram?","proud");
        add("creator","yes","bow","Abram as cortinas. Até as engrenagens vieram de gala.","Meus cumprimentos a quem deu corda ao salão.","clap");
        add("creator_music_box","shy","listen","Mais baixo, por favor. É a memória de uma festa.","Cabia na palma da mão. A saudade, nem tanto.","shy");
        add("far","rest","gaze","Sabe aquela colina azul, bem depois da estrada? É pra lá.","Faz tempo que não sinto vontade de andar sem mapa.","smile");
        add("flurry","surprise","spin","Um floco, dois… Já perdi a conta. Deem espaço!","Com esse giro eu varri a praça inteira.","laugh");
        add("lava_chicken","laugh","shrug","Jurei nunca disputar palco com uma galinha.","Retiro o que disse. Amanhã quero um dueto.","bow");
        add("mall","yes","smile","Fechem os olhos. Imaginem as vitrines todas acesas.","Saí de lá sem gastar uma única esmeralda.","salute");
        add("mellohi","sad","dance","Um passo para o par que veio. Dois para o que faltou.","Fica aqui comigo só mais um instante?","sigh");
        add("otherside","surprise","dance","Uma porta se abriu no meio da frase. Escutem!","Quase fui junto. Ainda bem que você ficou deste lado.","smile");
        add("pigstep","yes","proud","Tirem a mesa do caminho. Essa marca o chão com o salto.","A sola da minha bota acaba de aprender uma língua nova.","salute");
        add("precipice","effort","point","É aquele segundo em que a ponte cede e o pé ainda está no ar.","Pronto. Pode soltar a minha manga agora.","wink");
        add("relic","love","gaze","Quanto tempo você acha que uma melodia aguenta debaixo da terra?","Alguém tocou isso antes de existir esta rua.","bow");
        add("stal","yes","wink","Atrás do tempo, só um fio. É aí que mora o charme.","E pensar que o silêncio também sabe fazer solo.","clap");
        add("strad","rest","dance","Devagar nos ombros. Como se o piso fosse um barco.","Vou levar esse balanço comigo pela estrada.","hair");
        add("tears","sad","listen","Não precisa disfarçar. Eu também senti.","Deixa a última nota secar sozinha.","sigh");
        add("wait","question","shrug","Ainda dá tempo de mais uma volta antes de partir?","Engraçado… agora já não tenho tanta pressa.","smile");
        add("ward","surprise","spin","Ia buscar uma coroa de flores. Acabei puxando uma cadeira pra dançar.","Bela rasteira, maestro. Caí de pé.","bow");
    }
    static void add(String k,String voice,String move,String open,String close,String end){
        if(ALL.put(k,new Response(voice,move+"_"+k,open,close,end))!=null)throw new IllegalStateException(k);
    }
    static Set<String> keys(){return Set.copyOf(ALL.keySet());}
    static String key(String raw){
        if(LOCAL.containsKey(raw))return raw;
        if(raw.startsWith("minecraft:"))raw=raw.substring(10);
        if(raw.startsWith("music_disc_")||raw.startsWith("music_disc."))raw=raw.substring(11);
        return ALL.containsKey(raw)?raw:"other";
    }
    static String source(String k){return k.isEmpty()?"":ALL.containsKey(k)?"minecraft:music_disc_"+k:LOCAL.containsKey(k)?k:"mod:unknown";}
    static Response response(String k){return ALL.getOrDefault(k,LOCAL.getOrDefault(k,OTHER));}
}
