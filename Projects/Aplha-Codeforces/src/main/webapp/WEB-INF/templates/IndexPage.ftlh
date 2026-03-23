<link rel="stylesheet" type="text/css" href="css/index.css">
<#import "commons.ftlh" as c>

<@c.page>
    <div class="articles-class">
        <div class="noData">
            No data.
        </div>
        <div class="articles-list">
            <template>
                <article>
                    <div class="title"></div>
                    <div class="information"></div>
                    <div class="body"><p></p></div>
                </article>
            </template>
        </div>
    </div>
    <script>
        $(function () {
            const $noData = $(".articles-class .noData");
            $noData.text("Loading...");
            $.ajax({
                url: "/article",
                type: "POST",
                dataType: "json",
                data: {
                    action: "findAll"
                },
                success: function (response) {
                    console.log("find all articles success");
                    const articles = response["articles"];
                    if (articles.length === 0) {
                        $noData.text("No articles yet.");
                        return;
                    }
                    articles.forEach(function (article) {
                        $noData.hide();
                        if (!article.hidden) {
                            const $ar = $($(".articles-class template").prop("content")).clone();
                            $ar.find(".title").text(article.title);
                            $ar.find(".information").text("By " + article.user.login + ", " + article.creationTime);
                            $ar.find(".body p").text(article.text);
                            $(".articles-list").append($ar);
                        }
                    })
                }
            })

            return false;
        })
    </script>
</@c.page>
