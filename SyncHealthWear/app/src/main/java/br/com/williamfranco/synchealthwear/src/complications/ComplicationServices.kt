package br.com.williamfranco.synchealthwear.src.complications

import android.app.PendingIntent
import android.content.Intent
import androidx.wear.watchface.complications.data.ComplicationData
import androidx.wear.watchface.complications.data.ComplicationType
import androidx.wear.watchface.complications.data.PlainComplicationText
import androidx.wear.watchface.complications.data.ShortTextComplicationData
import androidx.wear.watchface.complications.datasource.ComplicationDataSourceService
import androidx.wear.watchface.complications.datasource.ComplicationRequest
import br.com.williamfranco.synchealthwear.MainActivity

class StepsComplicationService : ComplicationDataSourceService() {
    override fun onComplicationRequest(
        request: ComplicationRequest,
        listener: ComplicationDataSourceService.ComplicationRequestListener,
    ) {
        val intent = Intent(this, MainActivity::class.java)
        val pending = PendingIntent.getActivity(
            this, 0, intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
        val data = ShortTextComplicationData.Builder(
            text = PlainComplicationText.Builder("Passos").build(),
            contentDescription = PlainComplicationText.Builder("Passos do dia").build(),
        )
            .setTapAction(pending)
            .build()
        listener.onComplicationData(data)
    }

    override fun getPreviewData(type: ComplicationType): ComplicationData? =
        ShortTextComplicationData.Builder(
            text = PlainComplicationText.Builder("8.5k").build(),
            contentDescription = PlainComplicationText.Builder("Passos").build(),
        ).build()
}

class HydrationComplicationService : ComplicationDataSourceService() {
    override fun onComplicationRequest(
        request: ComplicationRequest,
        listener: ComplicationDataSourceService.ComplicationRequestListener,
    ) {
        val intent = Intent(this, MainActivity::class.java)
        val pending = PendingIntent.getActivity(
            this, 1, intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
        val data = ShortTextComplicationData.Builder(
            text = PlainComplicationText.Builder("Água").build(),
            contentDescription = PlainComplicationText.Builder("Hidratação do dia").build(),
        )
            .setTapAction(pending)
            .build()
        listener.onComplicationData(data)
    }

    override fun getPreviewData(type: ComplicationType): ComplicationData? =
        ShortTextComplicationData.Builder(
            text = PlainComplicationText.Builder("1.2L").build(),
            contentDescription = PlainComplicationText.Builder("Hidratação").build(),
        ).build()
}

class SleepComplicationService : ComplicationDataSourceService() {
    override fun onComplicationRequest(
        request: ComplicationRequest,
        listener: ComplicationDataSourceService.ComplicationRequestListener,
    ) {
        val intent = Intent(this, MainActivity::class.java)
        val pending = PendingIntent.getActivity(
            this, 2, intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
        val data = ShortTextComplicationData.Builder(
            text = PlainComplicationText.Builder("Sono").build(),
            contentDescription = PlainComplicationText.Builder("Horas dormidas").build(),
        )
            .setTapAction(pending)
            .build()
        listener.onComplicationData(data)
    }

    override fun getPreviewData(type: ComplicationType): ComplicationData? =
        ShortTextComplicationData.Builder(
            text = PlainComplicationText.Builder("7h").build(),
            contentDescription = PlainComplicationText.Builder("Sono").build(),
        ).build()
}
