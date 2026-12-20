# Povos do Mundo – v0.1.0 (Forge 1.20.1)

Primeira versão dos itens: 5 armas, escudo, 4 peças de armadura, 5 Emblemas e bônus de set.
Criaturas, vilas e bosses ainda não estão incluídos.

## Conteúdo

| Tier | Raça | Peça | Arma | Requisito |
|---|---|---|---|---|
| 1 | Goblins | Escudo | Adaga | – |
| 2 | Kobolds | Botas | Martelo-Picareta | Emblema Goblin |
| 3 | Lizardfolk | Calças | Lança | Emblema Kobold |
| 4 | Anões | Peitoral | Machado Rúnico | Emblema Lizardfolk |
| 5 | Elfos | Capacete | Arco Élfico | Emblema Anão |

Os Emblemas têm **receita provisória** (esmeralda + 2 itens), só para teste. Ela sai quando os bosses existirem.

Os valores de bônus e habilidades são ajustáveis em `config/povosdomundo-common.toml`, que é criado quando o jogo abre pela primeira vez.

## Compilar no PC

1. Instalar o JDK 17 (Temurin 17, em adoptium.net).
2. Abrir esta pasta no IntelliJ IDEA e esperar o Gradle sincronizar.
3. Testar: `gradlew runClient`
4. Gerar o mod: `gradlew build`. O arquivo sai em `build/libs/povosdomundo-0.1.0.jar`.
5. Copiar o `.jar` para a pasta `mods` do modpack (Forge 1.20.1).
