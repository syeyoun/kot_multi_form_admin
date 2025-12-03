package org.example.admin.supabase

import io.github.jan.supabase.createSupabaseClient
import io.github.jan.supabase.postgrest.Postgrest
import io.github.jan.supabase.realtime.Realtime

object SupabaseClient {
    val client = createSupabaseClient(
        supabaseUrl = "https://bmfooaubafaqdfefmsrv.supabase.co",
        supabaseKey = "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJpc3MiOiJzdXBhYmFzZSIsInJlZiI6ImJtZm9vYXViYWZhcWRmZWZtc3J2Iiwicm9sZSI6ImFub24iLCJpYXQiOjE3NjExOTc1ODIsImV4cCI6MjA3Njc3MzU4Mn0.KenmDD0TVIcaqUPiE9EyCte0GgsEyJJfeqUdtsAhS_Q"
    ) {
        install(Postgrest)
        install(Realtime)
    }
}