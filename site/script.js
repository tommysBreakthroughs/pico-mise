(function () {
  "use strict";
  var config = window.MISE_CONFIG || {};
  var repo = String(config.repo || "").replace(/\/+$/, "");
  var links = {
    repo: repo,
    release: String(config.release || ""),
    video: String(config.video || "")
  };

  document.querySelectorAll("[data-link]").forEach(function (el) {
    var key = el.getAttribute("data-link");
    if (key === "video") {
      if (!links.video) {
        el.hidden = true;
        return;
      }
      el.hidden = false;
      el.href = links.video;
      el.classList.remove("is-missing");
      return;
    }
    var url = links[key];
    if (url) {
      el.href = url;
      el.classList.remove("is-missing");
    } else {
      el.classList.add("is-missing");
      el.removeAttribute("href");
    }
  });

  document.querySelectorAll("[data-doc]").forEach(function (el) {
    if (!repo) {
      el.classList.add("is-missing");
      el.removeAttribute("href");
      return;
    }
    el.href = repo + "/blob/main/" + el.getAttribute("data-doc");
  });
})();
