import customtkinter as ctk
from database import Database
from tkinter import filedialog
from PIL import Image
import json
import os

CONFIG_FILE = "config.json"

class App(ctk.CTk):
    def __init__(self):
        super().__init__()

        self.db = Database()
        self.title("Gestor de Liga de Póker")
        self.geometry("800x600")

        self.load_config()

        # Top frame for logo and settings
        top_frame = ctk.CTkFrame(self, height=50)
        top_frame.pack(side="top", fill="x", padx=10, pady=10)

        self.logo_label = ctk.CTkLabel(top_frame, text="")
        self.logo_label.pack(side="left", padx=10)
        self.update_logo_display()

        change_logo_button = ctk.CTkButton(top_frame, text="Cambiar Logo", command=self.change_logo)
        change_logo_button.pack(side="left", padx=10)


        # Create Tab View
        self.tab_view = ctk.CTkTabview(self, width=250)
        self.tab_view.pack(side="top", fill="both", expand=True, padx=20, pady=20)

        self.tab_view.add("Jugadores")
        self.tab_view.add("Torneos")
        self.tab_view.add("Clasificación")

        # Create frames for each tab
        self.player_tab = self.tab_view.tab("Jugadores")
        self.tournament_tab = self.tab_view.tab("Torneos")
        self.standings_tab = self.tab_view.tab("Clasificación")

        # --- Player Tab ---
        self.setup_player_tab()

        # --- Tournament Tab ---
        self.setup_tournament_tab()

        # --- Standings Tab ---
        self.setup_standings_tab()

        # Add a listener to refresh data when tabs are changed
        self.tab_view.configure(command=self.on_tab_change)

    def on_tab_change(self):
        # Refresh data depending on the selected tab
        selected_tab = self.tab_view.get()
        if selected_tab == "Jugadores":
            self.refresh_player_list()
        elif selected_tab == "Torneos":
            self.refresh_tournament_list()
        elif selected_tab == "Clasificación":
            self.refresh_standings_list()

    def setup_player_tab(self):
        # Clear existing widgets in the tab
        for widget in self.player_tab.winfo_children():
            widget.destroy()

        # Main frame for the player tab
        player_main_frame = ctk.CTkFrame(self.player_tab)
        player_main_frame.pack(fill="both", expand=True, padx=10, pady=10)

        # Button to add a new player
        add_player_button = ctk.CTkButton(player_main_frame, text="Añadir Jugador", command=self.add_player)
        add_player_button.pack(pady=10, padx=10, anchor="ne")

        # Scrollable frame for the player list
        self.player_list_frame = ctk.CTkScrollableFrame(player_main_frame, label_text="Lista de Jugadores")
        self.player_list_frame.pack(fill="both", expand=True, padx=10, pady=10)

        self.refresh_player_list()

    def refresh_player_list(self, players=None):
        if players is None:
            players = self.db.get_all_players()

        # Clear existing player widgets
        for widget in self.player_list_frame.winfo_children():
            widget.destroy()

        # Display players
        for player in players:
            player_id, name = player

            player_frame = ctk.CTkFrame(self.player_list_frame)
            player_frame.pack(fill="x", pady=5, padx=5)

            label = ctk.CTkLabel(player_frame, text=name, width=200)
            label.pack(side="left", padx=10)

            edit_button = ctk.CTkButton(player_frame, text="Editar", command=lambda p_id=player_id, p_name=name: self.edit_player(p_id, p_name))
            edit_button.pack(side="right", padx=5)

            delete_button = ctk.CTkButton(player_frame, text="Eliminar", command=lambda p_id=player_id: self.delete_player(p_id))
            delete_button.pack(side="right", padx=5)

    def add_player(self):
        dialog = ctk.CTkInputDialog(text="Introduce el nombre del nuevo jugador:", title="Añadir Jugador")
        player_name = dialog.get_input()
        if player_name:
            if self.db.add_player(player_name.strip()):
                self.refresh_player_list()
                # Also refresh other tabs that might need the new player info
                self.refresh_tournament_list()
            else:
                # You might want to show an error message here
                print(f"Error: El jugador '{player_name}' ya existe.")

    def edit_player(self, player_id, current_name):
        dialog = ctk.CTkInputDialog(text=f"Edita el nombre de {current_name}:", title="Editar Jugador")
        new_name = dialog.get_input()
        if new_name:
            if self.db.update_player(player_id, new_name.strip()):
                self.refresh_player_list()
                # Also refresh other tabs
                self.refresh_standings_list()
                self.refresh_tournament_list()
            else:
                print(f"Error: Ya existe un jugador con el nombre '{new_name}'.")

    def delete_player(self, player_id):
        # Here you might want a confirmation dialog
        self.db.delete_player(player_id)
        self.refresh_player_list()
        # Also refresh other tabs
        self.refresh_standings_list()
        self.refresh_tournament_list()

    def setup_tournament_tab(self):
        # Clear existing widgets
        for widget in self.tournament_tab.winfo_children():
            widget.destroy()

        # Main frame
        tournament_main_frame = ctk.CTkFrame(self.tournament_tab)
        tournament_main_frame.pack(fill="both", expand=True, padx=10, pady=10)

        # Button to add a new tournament
        add_tournament_button = ctk.CTkButton(
            tournament_main_frame, text="Registrar Nuevo Torneo", command=self.open_add_tournament_window
        )
        add_tournament_button.pack(pady=10, padx=10, anchor="ne")

        # Scrollable frame for the tournament list
        self.tournament_list_frame = ctk.CTkScrollableFrame(tournament_main_frame, label_text="Historial de Torneos")
        self.tournament_list_frame.pack(fill="both", expand=True, padx=10, pady=10)

        self.refresh_tournament_list()

    def refresh_tournament_list(self):
        for widget in self.tournament_list_frame.winfo_children():
            widget.destroy()

        tournaments = self.db.get_all_tournaments()
        for tournament in tournaments:
            tournament_id, date = tournament
            # A real app would format the date nicely
            date_formatted = date.split("T")[0]

            label = ctk.CTkLabel(self.tournament_list_frame, text=f"Torneo ID: {tournament_id} - Fecha: {date_formatted}")
            label.pack(anchor="w", padx=10, pady=2)

    def open_add_tournament_window(self):
        add_window = ctk.CTkToplevel(self)
        add_window.title("Registrar Nuevo Torneo")
        add_window.geometry("400x500")
        add_window.transient(self) # Keep window on top
        add_window.grab_set() # Modal behavior

        players = self.db.get_all_players()
        player_names = [player[1] for player in players]
        player_map = {name: player_id for player_id, name in players}

        # Add a default option
        player_names.insert(0, "- Sin seleccionar -")

        selections = []
        for i in range(9):
            rank = i + 1
            frame = ctk.CTkFrame(add_window)
            frame.pack(pady=5, padx=10, fill="x")
            label = ctk.CTkLabel(frame, text=f"Posición {rank}:")
            label.pack(side="left", padx=10)

            variable = ctk.StringVar(value=player_names[0])
            dropdown = ctk.CTkOptionMenu(frame, variable=variable, values=player_names)
            dropdown.pack(side="right", padx=10)
            selections.append(variable)

        def save_tournament():
            results_data = []
            selected_players = set()

            for i, var in enumerate(selections):
                player_name = var.get()
                if player_name != "- Sin seleccionar -":
                    if player_name in selected_players:
                        # Handle error: same player selected twice
                        print(f"Error: El jugador {player_name} ha sido seleccionado más de una vez.")
                        # In a real app, show a messagebox
                        return
                    selected_players.add(player_name)

                    player_id = player_map[player_name]
                    position = i + 1
                    points = self.calculate_points(position)
                    results_data.append((player_id, position, points))

            if results_data:
                self.db.add_tournament(results_data)
                self.refresh_tournament_list()
                self.refresh_standings_list()
                add_window.destroy()

        save_button = ctk.CTkButton(add_window, text="Guardar Torneo", command=save_tournament)
        save_button.pack(pady=20)

    def calculate_points(self, position):
        if position == 1: return 6
        if position == 2: return 5
        if position == 3: return 4
        if position in [4, 5]: return 3
        if position in [6, 7]: return 2
        if position in [8, 9]: return 1
        return 0

    def setup_standings_tab(self):
        # Clear existing widgets
        for widget in self.standings_tab.winfo_children():
            widget.destroy()

        # Main frame
        standings_main_frame = ctk.CTkFrame(self.standings_tab)
        standings_main_frame.pack(fill="both", expand=True, padx=10, pady=10)

        # Button to export report
        export_button = ctk.CTkButton(standings_main_frame, text="Exportar Informe", command=self.export_report)
        export_button.pack(pady=10, padx=10, anchor="ne")

        # Scrollable frame for the standings list
        self.standings_list_frame = ctk.CTkScrollableFrame(standings_main_frame, label_text="Clasificación General")
        self.standings_list_frame.pack(fill="both", expand=True, padx=10, pady=10)

        # Header
        self.header_frame = ctk.CTkFrame(self.standings_list_frame)
        self.header_frame.pack(fill="x", padx=5, pady=5)
        ctk.CTkLabel(self.header_frame, text="Jugador", font=ctk.CTkFont(weight="bold")).pack(side="left", padx=10)
        ctk.CTkLabel(self.header_frame, text="Puntos Totales", font=ctk.CTkFont(weight="bold")).pack(side="right", padx=10)

        self.refresh_standings_list()

    def refresh_standings_list(self):
        # A better implementation would be to have a separate content frame
        for widget in self.standings_list_frame.winfo_children():
            if widget != self.header_frame:
                 widget.destroy()

        standings = self.db.get_standings()
        for standing in standings:
            player_name, total_points = standing

            row_frame = ctk.CTkFrame(self.standings_list_frame)
            row_frame.pack(fill="x", padx=5, pady=2)

            ctk.CTkLabel(row_frame, text=player_name).pack(side="left", padx=10)
            ctk.CTkLabel(row_frame, text=str(total_points)).pack(side="right", padx=10)

    # --- Final Features Methods ---

    def load_config(self):
        if os.path.exists(CONFIG_FILE):
            with open(CONFIG_FILE, 'r') as f:
                self.config = json.load(f)
        else:
            self.config = {"logo_path": ""}

    def save_config(self):
        with open(CONFIG_FILE, 'w') as f:
            json.dump(self.config, f)

    def change_logo(self):
        filepath = filedialog.askopenfilename(
            title="Seleccionar Logo",
            filetypes=(("Archivos de imagen", "*.png *.jpg *.jpeg *.gif"), ("Todos los archivos", "*.*"))
        )
        if filepath:
            self.config["logo_path"] = filepath
            self.save_config()
            self.update_logo_display()

    def update_logo_display(self):
        logo_path = self.config.get("logo_path")
        if logo_path and os.path.exists(logo_path):
            try:
                logo_image = ctk.CTkImage(light_image=Image.open(logo_path), size=(100, 40))
                self.logo_label.configure(image=logo_image)
            except Exception as e:
                print(f"Error al cargar el logo: {e}")
                self.logo_label.configure(image=None)
        else:
            self.logo_label.configure(image=None)

    def export_report(self):
        report_path = filedialog.asksaveasfilename(
            defaultextension=".txt",
            filetypes=[("Archivos de Texto", "*.txt"), ("Todos los archivos", "*.*")],
            title="Guardar Informe de Clasificación"
        )
        if not report_path:
            return

        standings = self.db.get_standings()
        report_content = "Informe de Clasificación de la Liga de Póker\n"
        report_content += "=" * 40 + "\n\n"

        for i, (name, points) in enumerate(standings, 1):
            report_content += f"{i}. {name:<25} {points} puntos\n"

        try:
            with open(report_path, 'w', encoding='utf-8') as f:
                f.write(report_content)
        except Exception as e:
            print(f"Error al guardar el informe: {e}")


    def on_closing(self):
        self.db.close()
        self.destroy()

if __name__ == "__main__":
    app = App()
    app.protocol("WM_DELETE_WINDOW", app.on_closing)
    app.mainloop()
