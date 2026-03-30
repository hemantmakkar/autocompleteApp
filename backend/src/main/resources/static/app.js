(function () {
  const API = "";

  const input = document.getElementById("q");
  const list = document.getElementById("suggestions");
  let debounceTimer = null;
  let abort = null;
  let activeIndex = -1;

  function debounce(fn, ms) {
    return function () {
      const args = arguments;
      clearTimeout(debounceTimer);
      debounceTimer = setTimeout(function () {
        fn.apply(null, args);
      }, ms);
    };
  }

  function escapeHtml(s) {
    return s
      .replace(/&/g, "&amp;")
      .replace(/</g, "&lt;")
      .replace(/>/g, "&gt;")
      .replace(/"/g, "&quot;");
  }

  function highlightPrefix(term, prefix) {
    const t = term.toLowerCase();
    const p = prefix.trim().toLowerCase();
    if (!p || !t.startsWith(p)) {
      return escapeHtml(term);
    }
    const head = escapeHtml(term.slice(0, p.length));
    const tail = escapeHtml(term.slice(p.length));
    return "<mark>" + head + "</mark>" + tail;
  }

  async function fetchSuggestions(q) {
    if (abort) {
      abort.abort();
    }
    abort = new AbortController();
    const url = API + "/api/suggestions?q=" + encodeURIComponent(q);
    const res = await fetch(url, { signal: abort.signal });
    if (!res.ok) {
      throw new Error("Suggestions failed");
    }
    const data = await res.json();
    return data.suggestions || [];
  }

  function renderSuggestions(items, prefix) {
    list.innerHTML = "";
    activeIndex = items.length ? 0 : -1;
    if (!items.length) {
      list.hidden = true;
      input.setAttribute("aria-expanded", "false");
      return;
    }
    items.forEach(function (text, i) {
      const li = document.createElement("li");
      li.setAttribute("role", "option");
      li.id = "opt-" + i;
      li.setAttribute("aria-selected", i === 0 ? "true" : "false");
      li.innerHTML = highlightPrefix(text, prefix);
      li.addEventListener("mousedown", function (e) {
        e.preventDefault();
        commit(text);
      });
      list.appendChild(li);
    });
    list.hidden = false;
    input.setAttribute("aria-expanded", "true");
    input.setAttribute("aria-activedescendant", "opt-0");
  }

  function setActive(next) {
    const opts = list.querySelectorAll('[role="option"]');
    if (!opts.length) {
      return;
    }
    if (next < 0) {
      next = opts.length - 1;
    }
    if (next >= opts.length) {
      next = 0;
    }
    activeIndex = next;
    opts.forEach(function (el, i) {
      el.setAttribute("aria-selected", i === activeIndex ? "true" : "false");
    });
    input.setAttribute("aria-activedescendant", "opt-" + activeIndex);
  }

  const runSuggest = debounce(function () {
    const q = input.value;
    if (!q.trim()) {
      list.innerHTML = "";
      list.hidden = true;
      input.setAttribute("aria-expanded", "false");
      return;
    }
    fetchSuggestions(q)
      .then(function (items) {
        renderSuggestions(items, q);
      })
      .catch(function (err) {
        if (err.name === "AbortError") {
          return;
        }
        console.error(err);
      });
  }, 100);

  async function recordSearch(query) {
    const trimmed = query.trim();
    if (!trimmed) {
      return;
    }
    await fetch(API + "/api/searches", {
      method: "POST",
      headers: { "Content-Type": "application/json" },
      body: JSON.stringify({ query: trimmed }),
    });
  }

  function commit(text) {
    input.value = text;
    list.innerHTML = "";
    list.hidden = true;
    input.setAttribute("aria-expanded", "false");
    recordSearch(text);
  }

  input.addEventListener("input", runSuggest);

  input.addEventListener("keydown", function (e) {
    if (e.key === "ArrowDown") {
      if (!list.hidden && list.querySelectorAll('[role="option"]').length) {
        e.preventDefault();
        setActive(activeIndex + 1);
      }
    } else if (e.key === "ArrowUp") {
      if (!list.hidden && list.querySelectorAll('[role="option"]').length) {
        e.preventDefault();
        setActive(activeIndex - 1);
      }
    } else if (e.key === "Enter") {
      const opts = list.querySelectorAll('[role="option"]');
      if (!list.hidden && opts.length && activeIndex >= 0) {
        e.preventDefault();
        const text = opts[activeIndex].textContent.replace(/\s+/g, " ").trim();
        commit(text);
      } else {
        e.preventDefault();
        recordSearch(input.value);
      }
    } else if (e.key === "Escape") {
      list.hidden = true;
      input.setAttribute("aria-expanded", "false");
    }
  });
})();
