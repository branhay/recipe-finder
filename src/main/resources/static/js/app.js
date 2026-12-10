/* Recipe Finder front-end: ingredient chips, autocomplete, smart suggestions, dynamic form rows. */
(function () {
    "use strict";

    const debounce = (fn, ms) => {
        let t;
        return (...args) => { clearTimeout(t); t = setTimeout(() => fn(...args), ms); };
    };

    const getJson = async (url) => {
        try {
            const res = await fetch(url, { headers: { "Accept": "application/json" } });
            return res.ok ? res.json() : [];
        } catch (e) {
            return [];
        }
    };

    const normalize = (s) => s.toLowerCase().trim().replace(/\s+/g, " ");

    /* ---------- Mobile nav ---------- */
    document.querySelectorAll("[data-nav-toggle]").forEach((btn) => {
        btn.addEventListener("click", () => {
            const nav = document.querySelector("[data-nav]");
            const open = nav.classList.toggle("open");
            btn.setAttribute("aria-expanded", String(open));
        });
    });

    /* ---------- Confirm before destructive actions ---------- */
    document.querySelectorAll("form[data-confirm]").forEach((form) => {
        form.addEventListener("submit", (e) => {
            if (!window.confirm(form.dataset.confirm)) e.preventDefault();
        });
    });

    /* ---------- Search box with chips ---------- */
    const searchForms = [];

    document.querySelectorAll("[data-search-form]").forEach((form) => {
        const input = form.querySelector("[data-ingredient-input]");
        const chipsEl = form.querySelector("[data-chips]");
        const list = form.querySelector("[data-autocomplete]");
        const suggestBox = form.querySelector("[data-suggestions]");
        const suggestList = form.querySelector("[data-suggestion-list]");

        // Progressive enhancement: without JS the text input itself is submitted.
        const hidden = document.createElement("input");
        hidden.type = "hidden";
        hidden.name = "ingredients";
        form.appendChild(hidden);
        input.removeAttribute("name");

        let chips = [];
        let active = -1;

        const render = () => {
            chipsEl.innerHTML = "";
            chips.forEach((name, i) => {
                const chip = document.createElement("span");
                chip.className = "chip";
                chip.textContent = name;
                const x = document.createElement("button");
                x.type = "button";
                x.setAttribute("aria-label", "Remove " + name);
                x.textContent = "×";
                x.addEventListener("click", () => { chips.splice(i, 1); changed(); input.focus(); });
                chip.appendChild(x);
                chipsEl.appendChild(chip);
            });
            hidden.value = chips.join(", ");
            input.placeholder = chips.length ? "Add another ingredient…" : "Type an ingredient and press Enter, e.g. egg, tomato, onion";
        };

        const loadSuggestions = debounce(async () => {
            if (!chips.length) { suggestBox.hidden = true; return; }
            const names = await getJson("/api/ingredients/suggestions?have=" + encodeURIComponent(chips.join(",")));
            const fresh = names.filter((n) => !chips.includes(n));
            suggestList.innerHTML = "";
            fresh.forEach((n) => {
                const b = document.createElement("button");
                b.type = "button";
                b.className = "chip chip-add";
                b.textContent = "+ " + n;
                b.addEventListener("click", () => add(n));
                suggestList.appendChild(b);
            });
            suggestBox.hidden = fresh.length === 0;
        }, 200);

        const changed = () => { render(); loadSuggestions(); };

        const add = (raw, quiet) => {
            raw.split(/[,;\n]+/).map(normalize).filter(Boolean).forEach((name) => {
                if (!chips.includes(name) && chips.length < 20) chips.push(name);
            });
            input.value = "";
            closeList();
            if (quiet) render(); else changed();
        };

        const closeList = () => { list.hidden = true; list.innerHTML = ""; active = -1; };

        const highlight = (i) => {
            const items = list.querySelectorAll("li");
            items.forEach((li, j) => li.classList.toggle("active", j === i));
            active = i;
        };

        const autocomplete = debounce(async () => {
            const q = normalize(input.value);
            if (q.length < 1) { closeList(); return; }
            const names = (await getJson("/api/ingredients/autocomplete?q=" + encodeURIComponent(q)))
                .filter((n) => !chips.includes(n));
            list.innerHTML = "";
            names.forEach((n) => {
                const li = document.createElement("li");
                li.setAttribute("role", "option");
                li.textContent = n;
                li.addEventListener("mousedown", (e) => { e.preventDefault(); add(n); });
                list.appendChild(li);
            });
            list.hidden = names.length === 0;
            active = -1;
        }, 150);

        input.addEventListener("input", () => {
            if (input.value.includes(",")) { add(input.value); return; }
            autocomplete();
        });

        input.addEventListener("keydown", (e) => {
            const items = list.querySelectorAll("li");
            if (e.key === "ArrowDown" && items.length) {
                e.preventDefault(); highlight((active + 1) % items.length);
            } else if (e.key === "ArrowUp" && items.length) {
                e.preventDefault(); highlight((active - 1 + items.length) % items.length);
            } else if (e.key === "Enter") {
                if (active >= 0 && items[active]) {
                    e.preventDefault(); add(items[active].textContent);
                } else if (input.value.trim()) {
                    e.preventDefault(); add(input.value);
                } // empty input + Enter submits the form
            } else if (e.key === "Escape") {
                closeList();
            } else if (e.key === "Backspace" && !input.value && chips.length) {
                chips.pop(); changed();
            }
        });

        input.addEventListener("blur", () => setTimeout(closeList, 100));
        form.querySelector("[data-chip-input]").addEventListener("click", (e) => {
            if (e.target === e.currentTarget) input.focus();
        });

        form.addEventListener("submit", (e) => {
            if (input.value.trim()) add(input.value);
            if (!chips.length) { e.preventDefault(); input.focus(); }
        });

        // Pre-fill from the current query (results page). The server already shows
        // "add one of these" suggestions there, so skip the live ones until the user edits.
        if (input.value.trim()) add(input.value, true);
        else render();

        searchForms.push({ add });
    });

    // "Popular" quick-add chips on the home page
    document.querySelectorAll("[data-add-ingredient]").forEach((btn) => {
        btn.addEventListener("click", () => {
            if (searchForms[0]) searchForms[0].add(btn.dataset.addIngredient);
        });
    });

    /* ---------- Recipe form: dynamic ingredient rows ---------- */
    const rows = document.querySelector("[data-ingredient-rows]");
    if (rows) {
        const datalist = document.getElementById("ingredient-options");

        const newRow = () => {
            const row = document.createElement("div");
            row.className = "ingredient-row";
            row.innerHTML =
                '<input type="text" name="quantities" placeholder="Qty (e.g. 2 cups)" maxlength="60" aria-label="Quantity">' +
                '<input type="text" name="ingredientNames" placeholder="Ingredient" maxlength="80" list="ingredient-options" data-row-ingredient aria-label="Ingredient">' +
                '<button type="button" class="icon-button" data-remove-row aria-label="Remove row">✕</button>';
            rows.appendChild(row);
            return row;
        };

        document.querySelector("[data-add-row]").addEventListener("click", () => {
            newRow().querySelector("[data-row-ingredient]").focus();
        });

        rows.addEventListener("click", (e) => {
            if (!e.target.matches("[data-remove-row]")) return;
            const row = e.target.closest(".ingredient-row");
            if (rows.children.length > 1) row.remove();
            else row.querySelectorAll("input").forEach((i) => { i.value = ""; });
        });

        // Shared datalist powered by the autocomplete API
        const fill = debounce(async (q) => {
            const names = await getJson("/api/ingredients/autocomplete?q=" + encodeURIComponent(q));
            datalist.innerHTML = "";
            names.forEach((n) => {
                const opt = document.createElement("option");
                opt.value = n;
                datalist.appendChild(opt);
            });
        }, 150);

        rows.addEventListener("input", (e) => {
            if (e.target.matches("[data-row-ingredient]") && e.target.value.trim()) fill(normalize(e.target.value));
        });

        if (rows.children.length === 0) newRow();
    }
})();
