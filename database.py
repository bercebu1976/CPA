import sqlite3
import datetime

class Database:
    def __init__(self, db_name="poker_league.db"):
        self.conn = sqlite3.connect(db_name)
        self.cursor = self.conn.cursor()
        self.init_db()

    def init_db(self):
        self.cursor.execute("""
            CREATE TABLE IF NOT EXISTS players (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                name TEXT NOT NULL UNIQUE
            )
        """)
        self.cursor.execute("""
            CREATE TABLE IF NOT EXISTS tournaments (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                date TEXT NOT NULL
            )
        """)
        self.cursor.execute("""
            CREATE TABLE IF NOT EXISTS results (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                tournament_id INTEGER,
                player_id INTEGER,
                position INTEGER NOT NULL,
                points INTEGER NOT NULL,
                FOREIGN KEY (tournament_id) REFERENCES tournaments (id),
                FOREIGN KEY (player_id) REFERENCES players (id)
            )
        """)
        self.conn.commit()

    # --- Player Methods ---
    def add_player(self, name):
        try:
            self.cursor.execute("INSERT INTO players (name) VALUES (?)", (name,))
            self.conn.commit()
            return True
        except sqlite3.IntegrityError: # Handles UNIQUE constraint violation
            return False

    def get_all_players(self):
        self.cursor.execute("SELECT * FROM players ORDER BY name ASC")
        return self.cursor.fetchall()

    def update_player(self, player_id, new_name):
        try:
            self.cursor.execute("UPDATE players SET name = ? WHERE id = ?", (new_name, player_id))
            self.conn.commit()
            return True
        except sqlite3.IntegrityError:
            return False

    def delete_player(self, player_id):
        # Also delete related results
        self.cursor.execute("DELETE FROM results WHERE player_id = ?", (player_id,))
        self.cursor.execute("DELETE FROM players WHERE id = ?", (player_id,))
        self.conn.commit()

    # --- Tournament Methods ---
    def add_tournament(self, results_data):
        # results_data is a list of tuples: (player_id, position, points)
        try:
            # 1. Create the tournament record
            tournament_date = datetime.datetime.now().isoformat()
            self.cursor.execute("INSERT INTO tournaments (date) VALUES (?)", (tournament_date,))
            tournament_id = self.cursor.lastrowid

            # 2. Create the results records
            for player_id, position, points in results_data:
                self.cursor.execute(
                    "INSERT INTO results (tournament_id, player_id, position, points) VALUES (?, ?, ?, ?)",
                    (tournament_id, player_id, position, points)
                )

            self.conn.commit()
            return True
        except Exception as e:
            self.conn.rollback()
            print(f"Error adding tournament: {e}")
            return False

    def get_all_tournaments(self):
        # Returns a summary of tournaments
        self.cursor.execute("SELECT id, date FROM tournaments ORDER BY date DESC")
        return self.cursor.fetchall()

    def get_tournament_details(self, tournament_id):
        self.cursor.execute("""
            SELECT r.position, p.name, r.points
            FROM results r
            JOIN players p ON r.player_id = p.id
            WHERE r.tournament_id = ?
            ORDER BY r.position ASC
        """, (tournament_id,))
        return self.cursor.fetchall()

    # --- Standings Method ---
    def get_standings(self):
        self.cursor.execute("""
            SELECT p.name, IFNULL(SUM(r.points), 0) as total_points
            FROM players p
            LEFT JOIN results r ON p.id = r.player_id
            GROUP BY p.id, p.name
            ORDER BY total_points DESC
        """)
        return self.cursor.fetchall()

    def close(self):
        self.conn.close()
