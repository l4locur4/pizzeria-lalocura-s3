package cl.duoc.proyectopv.screen

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import cl.duoc.proyectopv.R

@Composable
fun LogoPizzeria(
    modifier: Modifier = Modifier,
    alto: Dp = 90.dp
) {
    Image(
        painter = painterResource(id = R.drawable.logo_pizzeria),
        contentDescription = "Logo de Pizzería La Locura",
        contentScale = ContentScale.Fit,
        modifier = modifier
            .fillMaxWidth()
            .height(alto)
            .wrapContentWidth(Alignment.CenterHorizontally)
    )
}