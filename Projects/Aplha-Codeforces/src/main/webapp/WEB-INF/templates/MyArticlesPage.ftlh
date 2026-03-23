<#-- @ftlvariable name="articles" type="java.util.List<ru.itmo.wp.model.domain.Article>" -->
<#import "commons.ftlh" as c>

<@c.page>
    <div class="datatable">
        <div class="caption">Your articles</div>
        <table>
            <thead>
            <tr>
                <th>Id</th>
                <th>Title</th>
                <th>Hide/Show</th>
            </tr>
            </thead>
            <tbody>
            <#list articles?reverse as article>
                <tr>
                    <td>${article.id}</td>
                    <td>${article.title}</td>
                    <td>
                        <button
                                class="toggle-hidden-btn"
                                data-articleId="${article.id}"
                                data-hidden="${article.hidden?string("true","false")}"
                                type="button">
                            <#if article.hidden>Show<#else>Hide</#if>
                        </button>
                    </td>
                </tr>
            </#list>
            </tbody>
        </table>
    </div>
    <script>
        $(function () {
            $(".datatable .toggle-hidden-btn").click(function () {
                if ($(this).data("pending")) {
                    return;
                }
                const $btn = $(this);
                $btn.attr("disabled", true);
                $btn.data("pending", true);
                const curValue = $btn.attr("data-hidden") === "true";
                const newValue = !curValue;
                const articleId = $btn.attr("data-articleId");
                $.ajax({
                    url: "/myArticles",
                    type: "POST",
                    dataType: "json",
                    data: {
                        action: "setHidden",
                        hidden: newValue,
                        articleId: articleId
                    },
                    success: function () {
                        $btn.attr("data-hidden", String(newValue));
                        $btn.text(newValue ? "Show" : "Hide");
                        notify("Article with id: " + articleId + " is " + (newValue ? "hidden" : "visible") + " now.");
                        $btn.data("pending", false);
                        $btn.attr("disabled", false);
                    }
                })

                return false;
            })
        })
    </script>
</@c.page>