package com.aurora.player.presentation.settings

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.unit.dp

private const val TMDB_KEY_PAGE = "https://www.themoviedb.org/settings/api"
private const val FANART_KEY_PAGE = "https://fanart.tv/get-an-api-key/"

/** Passo a passo das chaves de API, recolhido até o usuário pedir. */
@Composable
fun ApiTutorial() {
    var open by remember { mutableStateOf(false) }
    val links = LocalUriHandler.current

    OutlinedButton(onClick = { open = !open }) {
        Text(if (open) "Ocultar tutorial" else "Como funcionam as chaves de API? Ver tutorial")
    }
    if (!open) return

    @Composable
    fun card(title: String, lines: List<String>, link: Pair<String, String>? = null) {
        Surface(Modifier.fillMaxWidth().padding(top = 8.dp), shape = MaterialTheme.shapes.medium) {
            Column(Modifier.padding(14.dp)) {
                Text(title, color = MaterialTheme.colorScheme.primary, style = MaterialTheme.typography.titleSmall)
                lines.forEach { Text(it, Modifier.padding(top = 4.dp), style = MaterialTheme.typography.bodyMedium) }
                // Se não houver navegador, o endereço continua visível no texto do botão.
                link?.let { (label, address) ->
                    TextButton(onClick = { runCatching { links.openUri(address) } }) { Text("$label: $address") }
                }
            }
        }
    }

    card(
        "O que é uma chave de API",
        listOf(
            "É uma senha que o site de informações entrega a você para o aplicativo poder consultá-lo.",
            "Ela é pessoal: não envie a ninguém nem publique. O Aurora a guarda somente neste computador.",
            "Sem chave, o player funciona normalmente; só não baixa as informações daquele serviço.",
        ),
    )
    card(
        "TMDb: pôsteres, sinopses e episódios",
        listOf(
            "1. Crie uma conta em themoviedb.org e confirme o e-mail.",
            "2. Entre nas configurações da conta e abra a seção API.",
            "3. Peça uma chave de desenvolvedor para uso pessoal e preencha o formulário.",
            "4. Copie a API Key ou o token de leitura.",
            "5. Cole no campo \"Chave do TMDb\", logo abaixo, e clique em Salvar.",
            "6. Abra Streaming. A busca começa sozinha.",
            "Não achou uma obra? Abra-a e use \"Corrigir no TMDb\".",
        ),
        "Página da chave" to TMDB_KEY_PAGE,
    )
    card(
        "Fanart.tv: outras capas e fotos de artistas (opcional)",
        listOf(
            "1. Crie uma conta em fanart.tv.",
            "2. Na página de chaves, gere a sua chave pessoal.",
            "3. Cole no campo \"Chave do Fanart.tv\" e clique em Salvar.",
            "4. Em um filme ou série, use \"Trocar capa\" e \"Buscar no Fanart.tv\".",
        ),
        "Página da chave" to FANART_KEY_PAGE,
    )
    card(
        "Capas de músicas (não precisa de chave)",
        listOf(
            "Ligue \"Buscar capas e fotos na internet\". As capas vêm do MusicBrainz e do Cover Art Archive.",
            "Nomeie os arquivos como \"Artista - Música\" ou preencha as tags para encontrar mais resultados.",
            "A busca é lenta de propósito: o serviço permite uma consulta por segundo.",
        ),
    )
    card(
        "AcoustID: identificar música pelo som",
        listOf(
            "1. Entre em acoustid.org com uma conta.",
            "2. Registre um aplicativo para receber a chave do aplicativo.",
            "3. Copie também a sua chave de usuário, na página de chaves.",
            "4. Cole as duas nos campos do AcoustID e ligue a identificação.",
            "Só músicas sem artista são analisadas. O nome muda no Aurora; o arquivo não é alterado.",
            "O serviço é gratuito apenas para uso não comercial.",
        ),
        "Registrar aplicativo" to "https://acoustid.org/new-application",
    )
    card(
        "Se algo não funcionar",
        listOf(
            "\"Recusou a chave\": copie de novo, sem espaços, e salve.",
            "\"Sem conexão\": verifique a internet. O que já foi baixado continua disponível.",
            "Nada encontrado: confira o nome do arquivo. O Aurora só associa quando o resultado é seguro.",
        ),
    )
}
