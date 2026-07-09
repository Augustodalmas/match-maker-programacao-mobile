package com.example.ftecmobile;

import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.core.content.ContextCompat;
import androidx.navigation.NavController;
import androidx.navigation.fragment.NavHostFragment;

import com.example.ftecmobile.Utils.Util;

public class MainActivity extends AppCompatActivity {

    private NavController navController;
    private View customBottomNav;
    private ConstraintLayout topbar;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        NavHostFragment navHost =
                (NavHostFragment) getSupportFragmentManager()
                        .findFragmentById(R.id.nav_host);

        navController = navHost.getNavController();

        topbar = findViewById(R.id.topbarRoot);
        ImageView btnBack = findViewById(R.id.btnBack);

        customBottomNav = findViewById(R.id.customBottomNav);

        View navPartidas = findViewById(R.id.nav_partidas);
        View navDescobertas = findViewById(R.id.nav_descobertas);
        View navJogadores = findViewById(R.id.nav_jogadores);
        View navPerfil = findViewById(R.id.nav_perfil);
        View fabCenter = findViewById(R.id.fab_center);

        navPartidas.setOnClickListener(v ->
                Util.navigateBottomNav(navController, R.id.partidasFragment));

        navDescobertas.setOnClickListener(v ->
                Util.navigateBottomNav(navController, R.id.descobrirPartidasFragment));

        navJogadores.setOnClickListener(v ->
                Util.navigateBottomNav(navController, R.id.conviteJogadoresFragment));

        navPerfil.setOnClickListener(v ->
                Util.navigateBottomNav(navController, R.id.perfilFragment));

        fabCenter.setOnClickListener(v ->
                Util.navigateBottomNav(navController, R.id.cadastroPartidaFragment));

        navController.addOnDestinationChangedListener((controller, destination, arguments) -> {

            int destId = destination.getId();

            btnBack.setVisibility(isTopLevel(destId) ? View.GONE : View.VISIBLE);
            customBottomNav.setVisibility(showBottomNav(destId) ? View.VISIBLE : View.GONE);

            trocarCorTopbar(destId);
            trocarCorNavbar(destId);
            atualizarSelecaoNav(destId, navDescobertas, navPartidas, navJogadores, navPerfil);
        });

        btnBack.setOnClickListener(v -> {
            if (!navController.navigateUp()) {
                finish();
            }
        });
    }

    private boolean isDestinoDark(int destinationId) {
        return destinationId == R.id.perfilFragment ||
                destinationId == R.id.editarPerfilFragment ||
                destinationId == R.id.historicoPartidasFragment ||
                destinationId == R.id.cadastroQuadraFragment ||
                destinationId == R.id.cadastroEnderecoFragment ||
                destinationId == R.id.avaliacoesFragment;
    }

    private void trocarCorTopbar(int destinationId) {
        int colorRes = isDestinoDark(destinationId) ? R.color.barra_escura : R.color.bg_light;
        topbar.setBackgroundColor(ContextCompat.getColor(this, colorRes));
    }

    private void trocarCorNavbar(int destinationId) {
        int colorRes = isDestinoDark(destinationId) ? R.color.barra_escura : R.color.bg_light;
        customBottomNav.setBackgroundColor(ContextCompat.getColor(this, colorRes));
    }

    private void atualizarSelecaoNav(int destId, View navDescobertas, View navPartidas, View navJogadores, View navPerfil) {
        setNavItemSelected(navDescobertas, destId == R.id.descobrirPartidasFragment);
        setNavItemSelected(navPartidas, destId == R.id.partidasFragment);
        setNavItemSelected(navJogadores, destId == R.id.conviteJogadoresFragment);
        setNavItemSelected(navPerfil,
                destId == R.id.perfilFragment ||
                        destId == R.id.editarPerfilFragment ||
                        destId == R.id.historicoPartidasFragment);
    }

    private void setNavItemSelected(View navItem, boolean selected) {
        android.widget.LinearLayout layout = (android.widget.LinearLayout) navItem;
        ImageView icon = (ImageView) layout.getChildAt(0);
        TextView label = (TextView) layout.getChildAt(1);

        int color = selected
                ? ContextCompat.getColor(this, R.color.white)
                : ContextCompat.getColor(this, R.color.verde_principal);

        icon.setColorFilter(color);
        label.setTextColor(color);
        label.setAlpha(selected ? 1f : 0.5f);
        icon.setAlpha(selected ? 1f : 0.5f);
    }

    private boolean isTopLevel(int destId) {
        return destId == R.id.partidasFragment ||
                destId == R.id.descobrirPartidasFragment ||
                destId == R.id.conviteJogadoresFragment ||
                destId == R.id.cadastroPartidaFragment ||
                destId == R.id.perfilFragment;
    }

    private boolean showBottomNav(int destId) {
        return destId == R.id.partidasFragment ||
                destId == R.id.descobrirPartidasFragment ||
                destId == R.id.conviteJogadoresFragment ||
                destId == R.id.cadastroPartidaFragment ||
                destId == R.id.perfilFragment ||
                destId == R.id.partidaDetalheFragment ||
                destId == R.id.resultadoPartidaFragment ||
                destId == R.id.editarPerfilFragment ||
                destId == R.id.cadastroQuadraFragment ||
                destId == R.id.cadastroEnderecoFragment ||
                destId == R.id.avaliacoesFragment ||
                destId == R.id.historicoPartidasFragment;
    }
}